package be.iccbxl.pid.reservationsspringboot.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import be.iccbxl.pid.reservationsspringboot.dto.ShowFormDto;
import be.iccbxl.pid.reservationsspringboot.model.Show;
import be.iccbxl.pid.reservationsspringboot.service.LocationService;
import be.iccbxl.pid.reservationsspringboot.service.ShowAdminService;
import be.iccbxl.pid.reservationsspringboot.service.ShowExportService;
import be.iccbxl.pid.reservationsspringboot.service.ShowService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/shows")
public class AdminShowController {

    private final ShowService showService;
    private final ShowAdminService adminService;
    private final LocationService locationService;
    private final ShowExportService exportService;

    public AdminShowController(ShowService showService, ShowAdminService adminService,
                               LocationService locationService, ShowExportService exportService) {
        this.showService = showService;
        this.adminService = adminService;
        this.locationService = locationService;
        this.exportService = exportService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("shows", showService.getAll());
        return "admin/show/index";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("showForm", new ShowFormDto());
        return form(null, model);
    }

    @PostMapping
    public String store(@Valid @ModelAttribute("showForm") ShowFormDto dto, BindingResult result,
                        Model model, RedirectAttributes redirAttrs) {
        checkTitle(dto, null, result);
        if (result.hasErrors()) {
            return form(null, model);
        }

        adminService.create(dto);
        redirAttrs.addFlashAttribute("successMessage", "Spectacle ajouté avec succès.");
        return "redirect:/admin/shows";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirAttrs) {
        Show show = showService.get(id);
        if (show == null) {
            return notFound(redirAttrs);
        }

        model.addAttribute("showForm", ShowFormDto.from(show));
        return form(id, model);
    }

    @PutMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("showForm") ShowFormDto dto,
                         BindingResult result, Model model, RedirectAttributes redirAttrs) {
        if (showService.get(id) == null) {
            return notFound(redirAttrs);
        }

        checkTitle(dto, id, result);
        if (result.hasErrors()) {
            return form(id, model);
        }

        adminService.update(id, dto);
        redirAttrs.addFlashAttribute("successMessage", "Spectacle modifié avec succès.");
        return "redirect:/admin/shows";
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirAttrs) {
        Show show = showService.get(id);
        if (show == null) {
            return notFound(redirAttrs);
        }

        if (!show.getRepresentations().isEmpty()) {
            redirAttrs.addFlashAttribute("errorMessage",
                    "Impossible de supprimer ce spectacle : il a des représentations.");
            return "redirect:/admin/shows";
        }

        try {
            adminService.delete(id);
            redirAttrs.addFlashAttribute("successMessage", "Spectacle supprimé avec succès.");
        } catch (DataIntegrityViolationException e) {
            redirAttrs.addFlashAttribute("errorMessage",
                    "Impossible de supprimer ce spectacle : il est encore utilisé.");
        }
        return "redirect:/admin/shows";
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export() {
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("spectacles.csv").build().toString())
                .body(exportService.toCsv().getBytes(StandardCharsets.UTF_8));
    }

    // Le même formulaire sert à l'ajout (showId vide) et à la modification
    private String form(Long showId, Model model) {
        model.addAttribute("showId", showId);
        model.addAttribute("locations", locationService.getAll());
        return "admin/show/form";
    }

    private void checkTitle(ShowFormDto dto, Long id, BindingResult result) {
        if (!result.hasFieldErrors("title") && adminService.isTitleTaken(dto.getTitle(), id)) {
            result.rejectValue("title", "duplicate", "Un spectacle porte déjà ce titre");
        }
    }

    private String notFound(RedirectAttributes redirAttrs) {
        redirAttrs.addFlashAttribute("errorMessage", "Spectacle introuvable !");
        return "redirect:/admin/shows";
    }
}