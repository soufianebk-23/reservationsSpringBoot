package be.iccbxl.pid.reservationsspringboot.model;

import java.time.LocalDateTime;

import com.github.slugify.Slugify;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.OneToMany;
import jakarta.persistence.ManyToMany;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "shows")
public class Show {

    private static final Slugify SLUGIFY = Slugify.builder().build();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter(AccessLevel.NONE)
    @Column(unique = true)
    private String slug;

    private String title;
    private String description;

    @Column(name = "poster_url")
    private String posterUrl;

    /** Lieu de création du spectacle (optionnel) */
    @ManyToOne
    @JoinColumn(name = "location_id", nullable = true)
    private Location location;

    private boolean bookable;
    private double price;

    @Setter(AccessLevel.NONE)
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Setter(AccessLevel.NONE)
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "show")
    private List<Representation> representations = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    @ManyToMany(mappedBy = "shows")
    private List<ArtistType> artistTypes = new ArrayList<>();

    public Show(String title, String description, String posterUrl, Location location,
            boolean bookable, double price) {
        setTitle(title);
        this.description = description;
        this.posterUrl = posterUrl;
        this.location = location;
        this.bookable = bookable;
        this.price = price;
    }

    public void setTitle(String title) {
        this.title = title;
        this.slug = SLUGIFY.slugify(title);
    }

    public Show addRepresentation(Representation representation) {
        if (!representations.contains(representation)) {
            representations.add(representation);
            representation.setShow(this);
        }
        return this;
    }

    public Show removeRepresentation(Representation representation) {
        representations.remove(representation);
        return this;
    }

    public Show addArtistType(ArtistType artistType) {
        artistType.addShow(this);
        return this;
    }

    public Show removeArtistType(ArtistType artistType) {
        artistType.removeShow(this);
        return this;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return title;
    }
}