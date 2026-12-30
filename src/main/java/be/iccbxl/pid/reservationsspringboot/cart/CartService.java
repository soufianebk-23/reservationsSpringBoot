package be.iccbxl.pid.reservationsspringboot.cart;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.repository.RepresentationRepository;
import be.iccbxl.pid.reservationsspringboot.service.SeatService;

@Service
public class CartService {

    private final Cart cart;
    private final RepresentationRepository representationRepository;
    private final SeatService seatService;

    public CartService(Cart cart, RepresentationRepository representationRepository, SeatService seatService) {
        this.cart = cart;
        this.representationRepository = representationRepository;
        this.seatService = seatService;
    }

    // Les prix viennent toujours de la base, jamais du navigateur
    public List<CartLine> getLines() {
        List<CartLine> lines = new ArrayList<>();

        cart.getItems().forEach((id, seats) -> {
            Representation representation = representationRepository.findById(id).orElse(null);
            if (representation != null && representation.isBookable()) {
                lines.add(new CartLine(representation, seats));
            } else {
                cart.remove(id);
            }
        });

        return lines;
    }

    public BigDecimal getTotal(List<CartLine> lines) {
        return lines.stream().map(CartLine::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Retire du panier les sièges vendus entre-temps, et renvoie leur nom
    public List<String> removeTakenSeats() {
        List<String> removed = new ArrayList<>();

        for (CartLine line : getLines()) {
            Long id = line.getRepresentation().getId();
            Set<String> taken = seatService.getTakenSeats(id);
            List<String> free = line.getSeats().stream().filter(seat -> !taken.contains(seat)).toList();

            if (free.size() < line.getPlaces()) {
                line.getSeats().stream().filter(taken::contains)
                        .forEach(seat -> removed.add(line.getRepresentation().getShow().getTitle() + " " + seat));
                if (free.isEmpty()) {
                    cart.remove(id);
                } else {
                    cart.put(id, free);
                }
            }
        }

        return removed;
    }
}