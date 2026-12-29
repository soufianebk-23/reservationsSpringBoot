package be.iccbxl.pid.reservationsspringboot.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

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

@Getter
@NoArgsConstructor
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private CustomerOrder order;

    @ManyToOne
    @JoinColumn(name = "representation_id", nullable = false)
    private Representation representation;

    private int places;

    @Column(name = "unit_price")
    private BigDecimal unitPrice;

    public OrderItem(CustomerOrder order, Representation representation, int places) {
        this.order = order;
        this.representation = representation;
        this.places = places;
        this.unitPrice = BigDecimal.valueOf(representation.getShow().getPrice())
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(places));
    }
}