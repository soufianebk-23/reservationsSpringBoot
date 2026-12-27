package be.iccbxl.pid.reservationsspringboot.api.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import be.iccbxl.pid.reservationsspringboot.api.hateoas.ArtistModelAssembler;
import be.iccbxl.pid.reservationsspringboot.model.Artist;
import be.iccbxl.pid.reservationsspringboot.repository.ArtistRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
@Tag(name = "Artistes", description = "Consulter et gérer les artistes")
public class ArtistApiController {

    private final ArtistRepository repository;
    private final ArtistModelAssembler assembler;

    public ArtistApiController(ArtistRepository repository, ArtistModelAssembler assembler) {
        this.repository = repository;
        this.assembler = assembler;
    }

    @Operation(summary = "Lister tous les artistes")
    @GetMapping("/artists")
    public CollectionModel<EntityModel<Artist>> all() {
        List<EntityModel<Artist>> artists = ((List<Artist>) repository.findAll()).stream()
                .map(assembler::toModel)
                .toList();

        return CollectionModel.of(artists,
                linkTo(methodOn(ArtistApiController.class).all()).withSelfRel());
    }

    @Operation(summary = "Afficher un artiste")
    @GetMapping("/artists/{id}")
    public EntityModel<Artist> one(@PathVariable Long id) {
        return assembler.toModel(findArtist(id));
    }

    @Operation(summary = "Ajouter un artiste (admin)", security = @SecurityRequirement(name = "basicAuth"))
    @PostMapping("/admin/artists")
    public ResponseEntity<EntityModel<Artist>> newArtist(@Valid @RequestBody Artist newArtist) {
        newArtist.setId(null);
        EntityModel<Artist> model = assembler.toModel(repository.save(newArtist));

        return ResponseEntity
                .created(model.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(model);
    }

    @Operation(summary = "Modifier un artiste (admin)", security = @SecurityRequirement(name = "basicAuth"))
    @PutMapping("/admin/artists/{id}")
    public ResponseEntity<EntityModel<Artist>> replaceArtist(@Valid @RequestBody Artist newArtist,
                                                             @PathVariable Long id) {
        Artist artist = findArtist(id);
        artist.setFirstname(newArtist.getFirstname());
        artist.setLastname(newArtist.getLastname());

        return ResponseEntity.ok(assembler.toModel(repository.save(artist)));
    }

    @Operation(summary = "Supprimer un artiste (admin)", security = @SecurityRequirement(name = "basicAuth"))
    @DeleteMapping("/admin/artists/{id}")
    public ResponseEntity<Void> deleteArtist(@PathVariable Long id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Artiste lié à une fonction ou à un spectacle");
        }
        return ResponseEntity.noContent().build();
    }

    private Artist findArtist(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artiste introuvable"));
    }
}