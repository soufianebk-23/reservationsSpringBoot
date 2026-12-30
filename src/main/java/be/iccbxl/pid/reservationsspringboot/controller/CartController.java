package be.iccbxl.pid.reservationsspringboot.controller;

import java.util.Collections;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import be.iccbxl.pid.reservationsspringboot.cart.Cart;
import be.iccbxl.pid.reservationsspringboot.cart.CartLine;
import be.iccbxl.pid.reservationsspringboot.cart.CartService;
import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.repository.RepresentationRepository;
import be.iccbxl.pid.reservationsspringboot.service.SeatService;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final Cart cart;
    private final CartService cartService;
    private final SeatService seatService;
    private final RepresentationRepository representationRepository;

    public CartController(Cart cart, CartService cartService, SeatService seatService,
                          RepresentationRepository representationRepository) {
        this.cart = cart;
        this.cartService = cartService;
        this.seatService = seatService;
        this.representationRepository = representationRepository;
    }

    @GetMapping
    public String index(Model model) {
        addLines(model, cartService.getLines());
        return "cart/index";
    }

    // Enregistre les sièges choisis pour une représentation
    @PostMapping("/items/{id}")
    public String add(@PathVariable Long id, @RequestParam(defaultValue = "") List<String> seats,
                      RedirectAttributes redirAttrs) {
        Representation representation = representationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Représentation introuvable"));

        if (!representation.isBookable()) {
            redirAttrs.addFlashAttribute("errorMessage", "Cette représentation n'est pas réservable.");
            return "redirect:/shows/" + representation.getShow().getId();
        }

        List<String> chosen = seatService.keepValid(seats);

        if (chosen.isEmpty() || chosen.size() > Cart.MAX_PLACES) {
            redirAttrs.addFlashAttribute("errorMessage", "Choisissez entre 1 et " + Cart.MAX_PLACES + " sièges.");
            return "redirect:/representations/" + id + "/book";
        }

        if (!Collections.disjoint(chosen, seatService.getTakenSeats(id))) {
            redirAttrs.addFlashAttribute("errorMessage", "Un des sièges choisis vient d'être pris.");
            return "redirect:/representations/" + id + "/book";
        }

        cart.put(id, chosen);
        redirAttrs.addFlashAttribute("successMessage", "Sièges ajoutés au panier.");
        return "redirect:/cart";
    }

    @DeleteMapping("/items/{id}")
    public String remove(@PathVariable Long id) {
        cart.remove(id);
        return "redirect:/cart";
    }

    // Récapitulatif avant paiement (connexion obligatoire)
    @GetMapping("/checkout")
    public String checkout(Model model) {
        List<CartLine> lines = cartService.getLines();
        if (lines.isEmpty()) {
            return "redirect:/cart";
        }

        addLines(model, lines);
        return "cart/checkout";
    }

    private void addLines(Model model, List<CartLine> lines) {
        model.addAttribute("lines", lines);
        model.addAttribute("total", cartService.getTotal(lines));
    }
}