package be.iccbxl.pid.reservationsspringboot.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import be.iccbxl.pid.reservationsspringboot.cart.CartLine;
import be.iccbxl.pid.reservationsspringboot.model.CustomerOrder;
import be.iccbxl.pid.reservationsspringboot.model.DeliveryMethod;
import be.iccbxl.pid.reservationsspringboot.model.OrderStatus;
import be.iccbxl.pid.reservationsspringboot.model.Reservation;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.BookedSeatRepository;
import be.iccbxl.pid.reservationsspringboot.repository.OrderRepository;
import be.iccbxl.pid.reservationsspringboot.repository.ReservationRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ReservationRepository reservationRepository;
    private final BookedSeatRepository bookedSeatRepository;

    public OrderService(OrderRepository orderRepository, ReservationRepository reservationRepository,
                        BookedSeatRepository bookedSeatRepository) {
        this.orderRepository = orderRepository;
        this.reservationRepository = reservationRepository;
        this.bookedSeatRepository = bookedSeatRepository;
    }

    public List<CustomerOrder> getOrdersOf(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public CustomerOrder getOrder(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public List<Long> getPendingIdsBefore(LocalDateTime limit) {
        return orderRepository.findIdsCreatedBefore(OrderStatus.PENDING, limit);
    }

    // Les sièges sont bloqués ici : la base refuse un siège déjà pris
    @Transactional
    public CustomerOrder create(User user, List<CartLine> lines, DeliveryMethod deliveryMethod) {
        CustomerOrder order = new CustomerOrder(user, deliveryMethod);
        lines.forEach(line -> order.addItem(line.getRepresentation(), line.getSeats()));
        return orderRepository.save(order);
    }

    public void saveSessionId(CustomerOrder order, String sessionId) {
        order.setStripeSessionId(sessionId);
        orderRepository.save(order);
    }

    // Renvoie false si la commande était déjà payée : les réservations ne sont créées qu'une fois
    @Transactional
    public boolean markPaid(Long id) {
        int updated = orderRepository.changeStatus(id, OrderStatus.PENDING, OrderStatus.PAID, LocalDateTime.now());
        if (updated == 0) {
            return false;
        }

        CustomerOrder order = orderRepository.findById(id).orElseThrow();
        order.getItems().forEach(item -> {
            Reservation reservation = new Reservation(order.getUser(), item.getRepresentation(), item.getPlaces());
            reservation.setOrder(order);
            reservationRepository.save(reservation);
            item.getSeats().forEach(seat -> seat.setReservation(reservation));
        });
        return true;
    }

    // Annule une commande non payée et libère ses sièges
    @Transactional
    public void cancel(Long id) {
        if (orderRepository.changeStatus(id, OrderStatus.PENDING, OrderStatus.CANCELLED, null) > 0) {
            bookedSeatRepository.deleteByOrder(id);
        }
    }
}