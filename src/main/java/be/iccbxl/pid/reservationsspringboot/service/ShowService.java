package be.iccbxl.pid.reservationsspringboot.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.model.Location;
import be.iccbxl.pid.reservationsspringboot.model.Show;
import be.iccbxl.pid.reservationsspringboot.repository.ShowRepository;
import jakarta.persistence.criteria.Predicate;

@Service
public class ShowService {

    @Autowired
    private ShowRepository repository;

    public List<Show> getAll() {
        List<Show> shows = new ArrayList<>();
        repository.findAll().forEach(shows::add);
        return shows;
    }

    // Recherche paginée : chaque critère vide est ignoré
    public Page<Show> search(String keyword, Long locationId, Boolean bookable, Pageable pageable) {
        Specification<Show> criteria = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)));
            }

            if (locationId != null) {
                predicates.add(cb.equal(root.get("location").get("id"), locationId));
            }

            if (bookable != null) {
                predicates.add(cb.equal(root.get("bookable"), bookable));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return repository.findAll(criteria, pageable);
    }

    public Show get(long id) {
        return repository.findById(id).orElse(null);
    }

    public void add(Show show) {
        repository.save(show);
    }

    public void update(long id, Show show) {
        repository.save(show);
    }

    public void delete(long id) {
        repository.deleteById(id);
    }

    public List<Show> getFromLocation(Location location) {
        return repository.findByLocation(location);
    }
}