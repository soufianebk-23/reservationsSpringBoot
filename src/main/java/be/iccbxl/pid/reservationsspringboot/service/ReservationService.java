package be.iccbxl.pid.reservationsspringboot.service;

import java.util.List;

import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.model.Reservation;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.ReservationRepository;
import be.iccbxl.pid.reservationsspringboot.model.Representation;

@Service
public class ReservationService {

    private final ReservationRepository repository;

    public ReservationService(ReservationRepository repository) {
        this.repository = repository;
    }

    public List<Reservation> getReservationsOf(User user) {
        return repository.findByUser(user);
    }

    public Reservation getReservation(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void updatePlaces(Reservation reservation, int places) {
        reservation.setPlaces(places);
        repository.save(reservation);
    }
    public Reservation book(User user, Representation representation, int places) {
        return repository.save(new Reservation(user, representation, places));
    }
}