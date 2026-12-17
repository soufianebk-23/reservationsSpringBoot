package be.iccbxl.pid.reservationsspringboot.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "artist_type")
public class ArtistType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    @ManyToOne
    @JoinColumn(name = "type_id", nullable = false)
    private Type type;

    @Setter(AccessLevel.NONE)
    @ManyToMany
    @JoinTable(
            name = "artist_type_show",
            joinColumns = @JoinColumn(name = "artist_type_id"),
            inverseJoinColumns = @JoinColumn(name = "show_id"))
    private List<Show> shows = new ArrayList<>();

    public ArtistType(Artist artist, Type type) {
        this.artist = artist;
        this.type = type;
    }

    public ArtistType addShow(Show show) {
        if (!shows.contains(show)) {
            shows.add(show);
            show.getArtistTypes().add(this);
        }
        return this;
    }

    public ArtistType removeShow(Show show) {
        if (shows.remove(show)) {
            show.getArtistTypes().remove(this);
        }
        return this;
    }

    @Override
    public String toString() {
        return artist + " (" + type + ")";
    }
}