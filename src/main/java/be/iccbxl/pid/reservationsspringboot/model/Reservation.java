package be.iccbxl.pid.reservationsspringboot.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "representation_id", nullable = false)
    private Representation representation;

    @Min(value = 1, message = "Il faut réserver au moins une place")
    @Column(nullable = false)
    private int places;

    /** Commande payée (vide pour les anciennes réservations) */
    @ManyToOne
    @JoinColumn(name = "order_id")
    private CustomerOrder order;

    /** Une réservation payée ou passée ne peut plus être modifiée */
    public boolean isEditable() {
        return order == null && representation.isUpcoming();
    }


    @OneToMany(mappedBy = "reservation")
    @OrderBy("id")
    private List<BookedSeat> seats = new ArrayList<>();

    public String getSeatLabel() {
        return seats.stream().map(BookedSeat::getCode).collect(Collectors.joining(", "));
    }

    public Reservation(User user, Representation representation, int places) {
        this.user = user;
        this.representation = representation;
        this.places = places;
    }
}