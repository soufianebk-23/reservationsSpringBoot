package be.iccbxl.pid.reservationsspringboot.cart;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

@Component
@SessionScope
public class Cart implements Serializable {

    public static final int MAX_PLACES = 20;

    // id de la représentation -> nombre de places
    private final Map<Long, Integer> items = new LinkedHashMap<>();

    public Map<Long, Integer> getItems() {
        return new LinkedHashMap<>(items);
    }

    public void add(Long representationId, int places) {
        int total = items.getOrDefault(representationId, 0) + places;
        items.put(representationId, Math.min(total, MAX_PLACES));
    }

    public void update(Long representationId, int places) {
        if (items.containsKey(representationId)) {
            items.put(representationId, places);
        }
    }

    public void remove(Long representationId) {
        items.remove(representationId);
    }

    public void clear() {
        items.clear();
    }

    // Nombre total de places, affiché dans le menu
    public int getCount() {
        return items.values().stream().mapToInt(Integer::intValue).sum();
    }
}