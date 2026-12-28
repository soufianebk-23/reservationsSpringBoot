package be.iccbxl.pid.reservationsspringboot.controller;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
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

import be.iccbxl.pid.reservationsspringboot.model.Location;
import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.model.Show;
import be.iccbxl.pid.reservationsspringboot.repository.RepresentationRepository;
import be.iccbxl.pid.reservationsspringboot.service.LocationService;
import be.iccbxl.pid.reservationsspringboot.service.ShowService;

@Controller
@RequestMapping("/admin/shows/{showId}/representations")
public class AdminRepresentationController {

    private final ShowService showService;
    private final LocationService locationService;
    private final RepresentationRepository representationRepository;

    public AdminRepresentationController(ShowService showService, LocationService locationService,
                                         RepresentationRepository representationRepository) {
        this.showService = showService;
        this.locationService = locationService;
        this.representationRepository = representationRepository;
    }

    @GetMapping
    public String index(@PathVariable Long showId, Model model) {
        Show show = getShow(showId);
        List<Representation> representations = show.getRepresentations().stream()
                .sorted(Comparator.comparing(Representation::getWhen,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        model.addAttribute("show", show);
        model.addAttribute("representations", representations);
        model.addAttribute("locations", locationService.getAll());
        return "admin/representation/index";
    }

    @PostMapping
    public String store(@PathVariable Long showId,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime when,
                        @RequestParam(required = false) Long locationId,
                        RedirectAttributes redirAttrs) {
        Show show = getShow(showId);

        if (!when.isAfter(LocalDateTime.now())) {
            redirAttrs.addFlashAttribute("errorMessage", "La date doit être dans le futur.");
        } else if (show.getRepresentations().stream().anyMatch(r -> when.equals(r.getWhen()))) {
            redirAttrs.addFlashAttribute("errorMessage", "Cette date existe déjà pour ce spectacle.");
        } else {
            Location location = locationId == null ? null : locationService.get(locationId);
            representationRepository.save(new Representation(show, when, location));
            redirAttrs.addFlashAttribute("successMessage", "Date ajoutée avec succès.");
        }

        return "redirect:/admin/shows/" + showId + "/representations";
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long showId, @PathVariable Long id, RedirectAttributes redirAttrs) {
        Representation representation = representationRepository.findById(id)
                .filter(r -> r.getShow().getId().equals(showId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Représentation introuvable"));

        if (!representation.getReservations().isEmpty()) {
            redirAttrs.addFlashAttribute("errorMessage",
                    "Impossible de supprimer cette date : des places sont déjà réservées.");
        } else {
            try {
                representationRepository.delete(representation);
                redirAttrs.addFlashAttribute("successMessage", "Date supprimée avec succès.");
            } catch (DataIntegrityViolationException e) {
                redirAttrs.addFlashAttribute("errorMessage",
                        "Impossible de supprimer cette date : elle est encore utilisée.");
            }
        }

        return "redirect:/admin/shows/" + showId + "/representations";
    }

    private Show getShow(Long id) {
        Show show = showService.get(id);
        if (show == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Spectacle introuvable");
        }
        return show;
    }
}