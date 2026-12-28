package be.iccbxl.pid.reservationsspringboot.cart;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.RepresentationRepository;
import be.iccbxl.pid.reservationsspringboot.service.ReservationService;

@Service
public class CartService {

    private final Cart cart;
    private final RepresentationRepository representationRepository;
    private final ReservationService reservationService;

    public CartService(Cart cart, RepresentationRepository representationRepository,
                       ReservationService reservationService) {
        this.cart = cart;
        this.representationRepository = representationRepository;
        this.reservationService = reservationService;
    }

    // Les prix viennent toujours de la base, jamais du navigateur
    public List<CartLine> getLines() {
        List<CartLine> lines = new ArrayList<>();

        cart.getItems().forEach((id, places) -> {
            Representation representation = representationRepository.findById(id).orElse(null);
            if (representation != null && representation.isBookable()) {
                lines.add(new CartLine(representation, places));
            } else {
                cart.remove(id);
            }
        });

        return lines;
    }

    public BigDecimal getTotal(List<CartLine> lines) {
        return lines.stream().map(CartLine::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Toutes les réservations sont enregistrées, ou aucune
    @Transactional
    public void confirm(User user, List<CartLine> lines) {
        lines.forEach(line -> reservationService.book(user, line.getRepresentation(), line.getPlaces()));
    }
}