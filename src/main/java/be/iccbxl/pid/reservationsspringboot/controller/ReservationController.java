package be.iccbxl.pid.reservationsspringboot.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import be.iccbxl.pid.reservationsspringboot.model.Reservation;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;
import be.iccbxl.pid.reservationsspringboot.service.ReservationService;

@Controller
public class ReservationController {

    private final ReservationService service;
    private final UserRepository userRepository;

    public ReservationController(ReservationService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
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
    public String edit(@PathVariable Long id, Model model, Principal principal) {
        model.addAttribute("reservation", getMyReservation(id, principal));
        return "reservation/edit";
    }

    // Enregistrer la modification
    @PutMapping("/reservations/{id}")
    public String update(@PathVariable Long id, @RequestParam int places,
                         Principal principal, RedirectAttributes redirAttrs) {
        Reservation reservation = getMyReservation(id, principal);

        if (places < 1) {
            redirAttrs.addFlashAttribute("errorMessage", "Il faut réserver au moins une place.");
            return "redirect:/reservations/" + id + "/edit";
        }

        service.updatePlaces(reservation, places);
        redirAttrs.addFlashAttribute("successMessage", "Réservation modifiée avec succès.");
        return "redirect:/reservations/" + id;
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