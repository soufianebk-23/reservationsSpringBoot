package be.iccbxl.pid.reservationsspringboot.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import be.iccbxl.pid.reservationsspringboot.model.Artist;
import be.iccbxl.pid.reservationsspringboot.model.ArtistType;
import be.iccbxl.pid.reservationsspringboot.model.Show;
import be.iccbxl.pid.reservationsspringboot.service.LocationService;
import be.iccbxl.pid.reservationsspringboot.service.ShowService;

@Controller
public class ShowController {

    // Nombre de spectacles par page
    private static final int PAGE_SIZE = 10;

    // Tris autorisés
    private static final Sort BY_TITLE = Sort.by("title");
    private static final Map<String, Sort> SORTS = Map.of(
            "title", BY_TITLE,
            "price", Sort.by("price").and(BY_TITLE),
            "priceDesc", Sort.by("price").descending().and(BY_TITLE),
            "location", Sort.by("location.designation").and(BY_TITLE),
            "bookable", Sort.by("bookable").descending().and(BY_TITLE));

    private final ShowService service;
    private final LocationService locationService;

    public ShowController(ShowService service, LocationService locationService) {
        this.service = service;
        this.locationService = locationService;
    }

    @GetMapping("/shows")
    public String index(@RequestParam(defaultValue = "") String q,
                        @RequestParam(required = false) Long location,
                        @RequestParam(required = false) Boolean bookable,
                        @RequestParam(defaultValue = "title") String sort,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {

        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), PAGE_SIZE,
                SORTS.getOrDefault(sort, BY_TITLE));
        Page<Show> shows = service.search(q, location, bookable, pageRequest);

        model.addAttribute("shows", shows);
        model.addAttribute("locations", locationService.getAll());
        model.addAttribute("q", q);
        model.addAttribute("location", location);
        model.addAttribute("bookable", bookable);
        model.addAttribute("sort", sort);
        return "show/index";
    }

    @GetMapping("/shows/{id}")
    public String show(Model model, @PathVariable("id") long id) {
        Show show = service.get(id);
        if (show == null) {
            return "redirect:/shows";
        }

        // Regrouper les artistes du spectacle par fonction (auteur, comédien, scénographe)
        Map<String, List<Artist>> collaborateurs = new TreeMap<>();

        for (ArtistType at : show.getArtistTypes()) {
            String type = at.getType().getType();
            collaborateurs.computeIfAbsent(type, k -> new ArrayList<>()).add(at.getArtist());
        }

        model.addAttribute("collaborateurs", collaborateurs);
        model.addAttribute("show", show);
        return "show/show";
    }
}