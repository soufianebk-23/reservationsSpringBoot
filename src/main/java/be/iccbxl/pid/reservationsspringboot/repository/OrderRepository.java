package be.iccbxl.pid.reservationsspringboot.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import be.iccbxl.pid.reservationsspringboot.model.CustomerOrder;
import be.iccbxl.pid.reservationsspringboot.model.OrderStatus;
import be.iccbxl.pid.reservationsspringboot.model.User;

public interface OrderRepository extends CrudRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByUserOrderByCreatedAtDesc(User user);

    // Ne modifie la commande que si elle a encore l'ancien statut
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE CustomerOrder o SET o.status = :newStatus, o.paidAt = :paidAt "
            + "WHERE o.id = :id AND o.status = :oldStatus")
    int changeStatus(@Param("id") Long id, @Param("oldStatus") OrderStatus oldStatus,
                     @Param("newStatus") OrderStatus newStatus, @Param("paidAt") LocalDateTime paidAt);

    @Query("SELECT o.id FROM CustomerOrder o WHERE o.status = :status AND o.createdAt < :limit")
    List<Long> findIdsCreatedBefore(@Param("status") OrderStatus status, @Param("limit") LocalDateTime limit);
}