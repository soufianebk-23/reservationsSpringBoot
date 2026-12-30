package be.iccbxl.pid.reservationsspringboot.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.repository.BookedSeatRepository;

@Service
public class SeatService {

    private static final List<String> ROWS = List.of("A", "B", "C", "D", "E", "F", "G", "H");
    private static final int SEATS_PER_ROW = 10;

    private final BookedSeatRepository repository;

    public SeatService(BookedSeatRepository repository) {
        this.repository = repository;
    }

    // Plan de la salle : A -> [A1, A2, ...], B -> [B1, B2, ...]
    public Map<String, List<String>> getPlan() {
        Map<String, List<String>> plan = new LinkedHashMap<>();
        ROWS.forEach(row -> plan.put(row,
                IntStream.rangeClosed(1, SEATS_PER_ROW).mapToObj(number -> row + number).toList()));
        return plan;
    }

    public Set<String> getTakenSeats(Long representationId) {
        return repository.findCodesByRepresentation(representationId);
    }

    // Garde seulement les sièges qui existent, sans doublon et dans l'ordre du plan
    public List<String> keepValid(List<String> codes) {
        return getPlan().values().stream().flatMap(List::stream).filter(codes::contains).toList();
    }
}