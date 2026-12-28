package be.iccbxl.pid.reservationsspringboot.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "representations")
public class Representation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Spectacle joué */
    @ManyToOne
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    /** Date et heure de la représentation */
    @Column(name = "`when`")
    private LocalDateTime when;

    /** Lieu de la représentation (optionnel) */
    @ManyToOne
    @JoinColumn(name = "location_id", nullable = true)
    private Location location;

    /** Réservations faites pour cette représentation */
    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "representation")
    private List<Reservation> reservations = new ArrayList<>();

    public Representation(Show show, LocalDateTime when, Location location) {
        this.show = show;
        this.when = when;
        this.location = location;
    }

    /** La représentation n'a pas encore eu lieu */
    public boolean isUpcoming() {
        return when != null && when.isAfter(LocalDateTime.now());
    }

    /** Réservable : spectacle réservable et date future */
    public boolean isBookable() {
        return isUpcoming() && show.isBookable();
    }

    /** Nombre total de places réservées */
    public int getPlacesReservees() {
        return reservations.stream().mapToInt(Reservation::getPlaces).sum();
    }

    @Override
    public String toString() {
        return show + " - " + when;
    }
}