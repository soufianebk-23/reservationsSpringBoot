package be.iccbxl.pid.reservationsspringboot.controller;

import java.security.Principal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;

import be.iccbxl.pid.reservationsspringboot.cart.Cart;
import be.iccbxl.pid.reservationsspringboot.cart.CartLine;
import be.iccbxl.pid.reservationsspringboot.cart.CartService;
import be.iccbxl.pid.reservationsspringboot.model.CustomerOrder;
import be.iccbxl.pid.reservationsspringboot.model.DeliveryMethod;
import be.iccbxl.pid.reservationsspringboot.model.OrderStatus;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;
import be.iccbxl.pid.reservationsspringboot.service.EmailService;
import be.iccbxl.pid.reservationsspringboot.service.OrderService;
import be.iccbxl.pid.reservationsspringboot.service.PaymentService;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final Cart cart;
    private final CartService cartService;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final EmailService emailService;
    private final UserRepository userRepository;

    public OrderController(Cart cart, CartService cartService, OrderService orderService,
                           PaymentService paymentService, EmailService emailService, UserRepository userRepository) {
        this.cart = cart;
        this.cartService = cartService;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }

    // Mes commandes
    @GetMapping
    public String index(Model model, Principal principal) {
        User user = userRepository.findByLogin(principal.getName());
        model.addAttribute("orders", orderService.getOrdersOf(user));
        return "order/index";
    }

    // Transforme le panier en commande, puis envoie vers la page de paiement
    @PostMapping
    public String create(@RequestParam DeliveryMethod delivery, Principal principal, RedirectAttributes redirAttrs) {
        List<String> removed = cartService.removeTakenSeats();
        if (!removed.isEmpty()) {
            redirAttrs.addFlashAttribute("errorMessage",
                    "Sièges déjà pris, retirés de votre panier : " + String.join(", ", removed));
            return "redirect:/cart";
        }

        List<CartLine> lines = cartService.getLines();
        if (lines.isEmpty()) {
            return "redirect:/cart";
        }

        User user = userRepository.findByLogin(principal.getName());
        CustomerOrder order;
        try {
            order = orderService.create(user, lines, delivery);
        } catch (DataIntegrityViolationException e) {
            // Deux clients ont validé le même siège au même moment
            redirAttrs.addFlashAttribute("errorMessage", "Un des sièges vient d'être pris. Réessayez.");
            return "redirect:/cart";
        }

        cart.clear();
        return startPayment(order, redirAttrs);
    }

    // Retour de Stripe : on ne croit pas l'adresse, on demande à Stripe si c'est payé
    @GetMapping("/{id}/success")
    public String success(@PathVariable Long id, Principal principal, RedirectAttributes redirAttrs) {
        CustomerOrder order = getMyOrder(id, principal);

        try {
            if (order.isPaid() || paymentService.isPaid(paymentService.getSession(order))) {
                return finish(order, redirAttrs);
            }
        } catch (StripeException e) {
            return paymentError(e, redirAttrs);
        }

        redirAttrs.addFlashAttribute("errorMessage", "Le paiement n'est pas encore confirmé.");
        return "redirect:/orders";
    }

    @GetMapping("/{id}/cancel")
    public String cancel(RedirectAttributes redirAttrs) {
        redirAttrs.addFlashAttribute("errorMessage",
                "Paiement annulé. La commande reste en attente, vos sièges sont gardés environ 30 minutes.");
        return "redirect:/orders";
    }

    // Reprendre le paiement d'une commande en attente
    @GetMapping("/{id}/pay")
    public String pay(@PathVariable Long id, Principal principal, RedirectAttributes redirAttrs) {
        CustomerOrder order = getMyOrder(id, principal);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            redirAttrs.addFlashAttribute("errorMessage", "Cette commande est annulée.");
            return "redirect:/orders";
        }

        try {
            Session session = paymentService.getSession(order);
            if (order.isPaid() || paymentService.isPaid(session)) {
                return finish(order, redirAttrs);
            }
            if (session != null && "open".equals(session.getStatus())) {
                return "redirect:" + session.getUrl();
            }
            if (session != null && "expired".equals(session.getStatus())) {
                orderService.cancel(id);
                redirAttrs.addFlashAttribute("errorMessage", "Délai de paiement dépassé : la commande est annulée.");
                return "redirect:/orders";
            }
            if (session != null) {
                redirAttrs.addFlashAttribute("errorMessage", "Le paiement n'est pas encore confirmé.");
                return "redirect:/orders";
            }
        } catch (StripeException e) {
            return paymentError(e, redirAttrs);
        }

        if (order.getItems().stream().anyMatch(item -> !item.getRepresentation().isBookable())) {
            redirAttrs.addFlashAttribute("errorMessage", "Une représentation de cette commande n'est plus réservable.");
            return "redirect:/orders";
        }
        return startPayment(order, redirAttrs);
    }

    private String startPayment(CustomerOrder order, RedirectAttributes redirAttrs) {
        // Commande gratuite : pas de paiement
        if (order.getTotal().signum() == 0) {
            return finish(order, redirAttrs);
        }

        try {
            Session session = paymentService.createSession(order);
            orderService.saveSessionId(order, session.getId());
            return "redirect:" + session.getUrl();
        } catch (StripeException e) {
            return paymentError(e, redirAttrs);
        }
    }

    private String finish(CustomerOrder order, RedirectAttributes redirAttrs) {
        if (orderService.markPaid(order.getId())) {
            emailService.sendOrderMail(orderService.getOrder(order.getId()));
        }
        redirAttrs.addFlashAttribute("successMessage", "Commande payée, merci ! Vos places sont réservées.");
        return "redirect:/orders";
    }

    private String paymentError(StripeException e, RedirectAttributes redirAttrs) {
        logger.error("Erreur Stripe", e);
        redirAttrs.addFlashAttribute("errorMessage", "Le service de paiement est indisponible. Réessayez plus tard.");
        return "redirect:/orders";
    }

    private CustomerOrder getMyOrder(Long id, Principal principal) {
        CustomerOrder order = orderService.getOrder(id);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable");
        }

        User user = userRepository.findByLogin(principal.getName());
        if (!order.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette commande ne vous appartient pas");
        }
        return order;
    }
}