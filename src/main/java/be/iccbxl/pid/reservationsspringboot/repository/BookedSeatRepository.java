package be.iccbxl.pid.reservationsspringboot.repository;

import java.util.Set;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import be.iccbxl.pid.reservationsspringboot.model.BookedSeat;

public interface BookedSeatRepository extends CrudRepository<BookedSeat, Long> {

    @Query("SELECT s.code FROM BookedSeat s WHERE s.representation.id = :id")
    Set<String> findCodesByRepresentation(@Param("id") Long representationId);

    @Modifying
    @Query("DELETE FROM BookedSeat s WHERE s.orderItem.id IN "
            + "(SELECT i.id FROM OrderItem i WHERE i.order.id = :id)")
    void deleteByOrder(@Param("id") Long orderId);
}