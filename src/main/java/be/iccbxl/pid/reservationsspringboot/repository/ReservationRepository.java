package be.iccbxl.pid.reservationsspringboot.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import be.iccbxl.pid.reservationsspringboot.model.Reservation;
import be.iccbxl.pid.reservationsspringboot.model.User;

public interface ReservationRepository extends CrudRepository<Reservation, Long> {

    List<Reservation> findByUser(User user);
}