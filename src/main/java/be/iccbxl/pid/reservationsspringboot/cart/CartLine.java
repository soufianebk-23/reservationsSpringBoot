package be.iccbxl.pid.reservationsspringboot.cart;

import java.math.BigDecimal;

import be.iccbxl.pid.reservationsspringboot.model.Representation;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CartLine {

    private final Representation representation;
    private final int places;

    public BigDecimal getTotal() {
        return BigDecimal.valueOf(representation.getShow().getPrice())
                .multiply(BigDecimal.valueOf(places));
    }
}