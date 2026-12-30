package be.iccbxl.pid.reservationsspringboot.cart;

import java.math.BigDecimal;
import java.util.List;

import be.iccbxl.pid.reservationsspringboot.model.Representation;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CartLine {

    private final Representation representation;
    private final List<String> seats;

    public int getPlaces() {
        return seats.size();
    }

    public String getSeatLabel() {
        return String.join(", ", seats);
    }

    public BigDecimal getTotal() {
        return BigDecimal.valueOf(representation.getShow().getPrice())
                .multiply(BigDecimal.valueOf(getPlaces()));
    }
}