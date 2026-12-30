package be.iccbxl.pid.reservationsspringboot.cart;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

@Component
@SessionScope
public class Cart implements Serializable {

    public static final int MAX_PLACES = 20;

    // id de la représentation -> sièges choisis
    private final Map<Long, List<String>> items = new LinkedHashMap<>();

    public Map<Long, List<String>> getItems() {
        return new LinkedHashMap<>(items);
    }

    public List<String> getSeats(Long representationId) {
        return items.getOrDefault(representationId, List.of());
    }

    public void put(Long representationId, List<String> seats) {
        items.put(representationId, seats);
    }

    public void remove(Long representationId) {
        items.remove(representationId);
    }

    public void clear() {
        items.clear();
    }

    // Nombre total de places, affiché dans le menu
    public int getCount() {
        return items.values().stream().mapToInt(List::size).sum();
    }
}