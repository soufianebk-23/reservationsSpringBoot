package be.iccbxl.pid.reservationsspringboot.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import be.iccbxl.pid.reservationsspringboot.cart.Cart;
import be.iccbxl.pid.reservationsspringboot.cart.CartLine;
import be.iccbxl.pid.reservationsspringboot.cart.CartService;
import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.RepresentationRepository;
import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final Cart cart;
    private final CartService cartService;
    private final RepresentationRepository representationRepository;
    private final UserRepository userRepository;

    public CartController(Cart cart, CartService cartService,
                          RepresentationRepository representationRepository, UserRepository userRepository) {
        this.cart = cart;
        this.cartService = cartService;
        this.representationRepository = representationRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String index(Model model) {
        addLines(model, cartService.getLines());
        return "cart/index";
    }

    @PostMapping("/items/{id}")
    public String add(@PathVariable Long id, @RequestParam int places, RedirectAttributes redirAttrs) {
        Representation representation = representationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Représentation introuvable"));

        if (!representation.isBookable()) {
            redirAttrs.addFlashAttribute("errorMessage", "Cette représentation n'est pas réservable.");
            return "redirect:/shows/" + representation.getShow().getId();
        }

        if (!isValid(places, redirAttrs)) {
            return "redirect:/representations/" + id + "/book";
        }

        cart.add(id, places);
        redirAttrs.addFlashAttribute("successMessage", "Places ajoutées au panier.");
        return "redirect:/cart";
    }

    @PutMapping("/items/{id}")
    public String update(@PathVariable Long id, @RequestParam int places, RedirectAttributes redirAttrs) {
        if (isValid(places, redirAttrs)) {
            cart.update(id, places);
        }
        return "redirect:/cart";
    }

    @DeleteMapping("/items/{id}")
    public String remove(@PathVariable Long id) {
        cart.remove(id);
        return "redirect:/cart";
    }

    // Récapitulatif avant confirmation (connexion obligatoire)
    @GetMapping("/checkout")
    public String checkout(Model model) {
        List<CartLine> lines = cartService.getLines();
        if (lines.isEmpty()) {
            return "redirect:/cart";
        }

        addLines(model, lines);
        return "cart/checkout";
    }

    @PostMapping("/checkout")
    public String confirm(Principal principal, RedirectAttributes redirAttrs) {
        List<CartLine> lines = cartService.getLines();
        if (lines.isEmpty()) {
            return "redirect:/cart";
        }

        User user = userRepository.findByLogin(principal.getName());
        cartService.confirm(user, lines);
        cart.clear();
        redirAttrs.addFlashAttribute("successMessage", "Votre commande est confirmée !");
        return "redirect:/reservations";
    }

    private void addLines(Model model, List<CartLine> lines) {
        model.addAttribute("lines", lines);
        model.addAttribute("total", cartService.getTotal(lines));
    }

    private boolean isValid(int places, RedirectAttributes redirAttrs) {
        if (places < 1 || places > Cart.MAX_PLACES) {
            redirAttrs.addFlashAttribute("errorMessage",
                    "Le nombre de places doit être entre 1 et " + Cart.MAX_PLACES + ".");
            return false;
        }
        return true;
    }
}