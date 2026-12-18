package be.iccbxl.pid.reservationsspringboot.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import be.iccbxl.pid.reservationsspringboot.model.Artist;
import be.iccbxl.pid.reservationsspringboot.repository.ArtistRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ArtistApiController {

    private final ArtistRepository repository;

    public ArtistApiController(ArtistRepository repository) {
        this.repository = repository;
    }

    // GET : tous les artistes
    @GetMapping("/artists")
    public List<Artist> all() {
        return (List<Artist>) repository.findAll();
    }

    // GET : un artiste
    @GetMapping("/artists/{id}")
    public Artist one(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artiste introuvable"));
    }

    // POST : ajouter un artiste
    @PostMapping("/admin/artists")
    @ResponseStatus(HttpStatus.CREATED)
    public Artist newArtist(@Valid @RequestBody Artist newArtist) {
        newArtist.setId(null);
        return repository.save(newArtist);
    }

    // PUT : modifier un artiste
    @PutMapping("/admin/artists/{id}")
    public Artist replaceArtist(@Valid @RequestBody Artist newArtist, @PathVariable Long id) {
        Artist artist = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artiste introuvable"));

        artist.setFirstname(newArtist.getFirstname());
        artist.setLastname(newArtist.getLastname());
        return repository.save(artist);
    }

    // DELETE : supprimer un artiste
    @DeleteMapping("/admin/artists/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteArtist(@PathVariable Long id) {
        repository.deleteById(id);
    }
}