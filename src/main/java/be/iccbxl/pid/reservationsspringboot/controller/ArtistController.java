package be.iccbxl.pid.reservationsspringboot.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import be.iccbxl.pid.reservationsspringboot.model.Artist;
import be.iccbxl.pid.reservationsspringboot.service.ArtistService;
import jakarta.validation.Valid;

@Controller
public class ArtistController {

    private final ArtistService service;

    public ArtistController(ArtistService service) {
        this.service = service;
    }

    @GetMapping("/artists")
    public String index(Model model) {
        model.addAttribute("artists", service.getAllArtists());
        return "artist/index";
    }

    @GetMapping("/artists/{id}")
    public String show(@PathVariable("id") long id, Model model, RedirectAttributes redirAttrs) {
        Artist artist = service.getArtist(id);

        if (artist == null) {
            return notFound(redirAttrs);
        }

        model.addAttribute("artist", artist);
        return "artist/show";
    }

    @GetMapping("/artists/{id}/edit")
    public String edit(@PathVariable("id") long id, Model model, RedirectAttributes redirAttrs) {
        Artist artist = service.getArtist(id);

        if (artist == null) {
            return notFound(redirAttrs);
        }

        model.addAttribute("artist", artist);
        return "artist/edit";
    }

    @PutMapping("/artists/{id}/edit")
    public String update(@Valid @ModelAttribute("artist") Artist artist, BindingResult bindingResult,
                         @PathVariable("id") long id, Model model, RedirectAttributes redirAttrs) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("errorMessage", "Échec de la modification de l'artiste !");
            return "artist/edit";
        }

        if (service.getArtist(id) == null) {
            return notFound(redirAttrs);
        }

        artist.setId(id);
        service.updateArtist(id, artist);
        redirAttrs.addFlashAttribute("successMessage", "Artiste modifié avec succès.");
        return "redirect:/artists/" + id;
    }

    @GetMapping("/artists/create")
    public String create(Model model) {
        model.addAttribute("artist", new Artist());
        return "artist/create";
    }

    @PostMapping("/artists/create")
    public String store(@Valid @ModelAttribute("artist") Artist artist, BindingResult bindingResult,
                        Model model, RedirectAttributes redirAttrs) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("errorMessage", "Échec de la création de l'artiste !");
            return "artist/create";
        }

        service.addArtist(artist);
        redirAttrs.addFlashAttribute("successMessage", "Artiste créé avec succès.");
        return "redirect:/artists/" + artist.getId();
    }

    @DeleteMapping("/artists/{id}")
    public String delete(@PathVariable("id") long id, RedirectAttributes redirAttrs) {
        if (service.getArtist(id) == null) {
            return notFound(redirAttrs);
        }

        try {
            service.deleteArtist(id);
            redirAttrs.addFlashAttribute("successMessage", "Artiste supprimé avec succès.");
        } catch (DataIntegrityViolationException e) {
            // La base refuse : l'artiste est encore lié à une fonction ou à un spectacle
            redirAttrs.addFlashAttribute("errorMessage",
                    "Impossible de supprimer cet artiste : il est lié à une fonction ou à un spectacle.");
        }

        return "redirect:/artists";
    }

    private String notFound(RedirectAttributes redirAttrs) {
        redirAttrs.addFlashAttribute("errorMessage", "Artiste introuvable !");
        return "redirect:/artists";
    }
}