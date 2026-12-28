package be.iccbxl.pid.reservationsspringboot.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.model.Reservation;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.RepresentationRepository;
import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;
import be.iccbxl.pid.reservationsspringboot.service.ReservationService;

@Controller
public class ReservationController {

    private final ReservationService service;
    private final UserRepository userRepository;
    private final RepresentationRepository representationRepository;

    public ReservationController(ReservationService service, UserRepository userRepository,
                                 RepresentationRepository representationRepository) {
        this.service = service;
        this.userRepository = userRepository;
        this.representationRepository = representationRepository;
    }

    // Liste de mes réservations
    @GetMapping("/reservations")
    public String index(Model model, Principal principal) {
        User user = userRepository.findByLogin(principal.getName());
        model.addAttribute("reservations", service.getReservationsOf(user));
        return "reservation/index";
    }

    // Détail d'une réservation
    @GetMapping("/reservations/{id}")
    public String show(@PathVariable Long id, Model model, Principal principal) {
        model.addAttribute("reservation", getMyReservation(id, principal));
        return "reservation/show";
    }

    // Formulaire de modification
    @GetMapping("/reservations/{id}/edit")
    public String edit(@PathVariable Long id, Model model, Principal principal, RedirectAttributes redirAttrs) {
        Reservation reservation = getMyReservation(id, principal);

        if (!reservation.getRepresentation().isUpcoming()) {
            return tooLate(id, redirAttrs);
        }

        model.addAttribute("reservation", reservation);
        return "reservation/edit";
    }

    // Enregistrer la modification
    @PutMapping("/reservations/{id}")
    public String update(@PathVariable Long id, @RequestParam int places,
                         Principal principal, RedirectAttributes redirAttrs) {
        Reservation reservation = getMyReservation(id, principal);

        if (!reservation.getRepresentation().isUpcoming()) {
            return tooLate(id, redirAttrs);
        }

        if (places < 1) {
            redirAttrs.addFlashAttribute("errorMessage", "Il faut réserver au moins une place.");
            return "redirect:/reservations/" + id + "/edit";
        }

        service.updatePlaces(reservation, places);
        redirAttrs.addFlashAttribute("successMessage", "Réservation modifiée avec succès.");
        return "redirect:/reservations/" + id;
    }

    // Formulaire de réservation
    @GetMapping("/representations/{id}/book")
    public String bookForm(@PathVariable Long id, Model model, RedirectAttributes redirAttrs) {
        Representation representation = getRepresentation(id);

        if (!representation.isBookable()) {
            return notBookable(representation, redirAttrs);
        }

        model.addAttribute("representation", representation);
        return "reservation/book";
    }

    // Enregistrer la réservation
    @PostMapping("/representations/{id}/book")
    public String book(@PathVariable Long id, @RequestParam int places,
                       Principal principal, RedirectAttributes redirAttrs) {
        Representation representation = getRepresentation(id);

        if (!representation.isBookable()) {
            return notBookable(representation, redirAttrs);
        }

        if (places < 1) {
            redirAttrs.addFlashAttribute("errorMessage", "Il faut réserver au moins une place.");
            return "redirect:/representations/" + id + "/book";
        }

        User user = userRepository.findByLogin(principal.getName());
        Reservation reservation = service.book(user, representation, places);

        redirAttrs.addFlashAttribute("successMessage", "Réservation confirmée !");
        return "redirect:/reservations/" + reservation.getId();
    }

    // Date passée ou spectacle non réservable : retour à la fiche avec un message
    private String notBookable(Representation representation, RedirectAttributes redirAttrs) {
        redirAttrs.addFlashAttribute("errorMessage", "Cette représentation n'est pas réservable.");
        return "redirect:/shows/" + representation.getShow().getId();
    }

    private String tooLate(Long id, RedirectAttributes redirAttrs) {
        redirAttrs.addFlashAttribute("errorMessage", "Cette représentation est passée, elle ne peut plus être modifiée.");
        return "redirect:/reservations/" + id;
    }

    private Representation getRepresentation(Long id) {
        return representationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Représentation introuvable"));
    }

    // Vérifie que la réservation existe et appartient à l'utilisateur connecté
    private Reservation getMyReservation(Long id, Principal principal) {
        Reservation reservation = service.getReservation(id);

        if (reservation == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation introuvable");
        }

        if (!reservation.getUser().getLogin().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette réservation ne vous appartient pas");
        }

        return reservation;
    }
}