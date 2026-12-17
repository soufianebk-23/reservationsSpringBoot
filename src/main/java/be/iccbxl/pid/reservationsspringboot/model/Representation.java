package be.iccbxl.pid.reservationsspringboot.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.AccessLevel;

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

    @Setter(AccessLevel.NONE)
    @ManyToMany
    @JoinTable(
            name = "reservations",
            joinColumns = @JoinColumn(name = "representation_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"))
    private List<User> users = new ArrayList<>();

    public Representation addUser(User user) {
        if (!users.contains(user)) {
            users.add(user);
            user.getRepresentations().add(this);
        }
        return this;
    }

    public Representation removeUser(User user) {
        if (users.remove(user)) {
            user.getRepresentations().remove(this);
        }
        return this;
    }

    public Representation(Show show, LocalDateTime when, Location location) {
        this.show = show;
        this.when = when;
        this.location = location;
    }

    @Override
    public String toString() {
        return show + " - " + when;
    }
}