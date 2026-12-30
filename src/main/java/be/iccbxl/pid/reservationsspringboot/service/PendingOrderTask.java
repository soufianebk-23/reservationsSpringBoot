package be.iccbxl.pid.reservationsspringboot.service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;

@Component
public class PendingOrderTask {

    private static final Logger logger = LoggerFactory.getLogger(PendingOrderTask.class);

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final EmailService emailService;

    public PendingOrderTask(OrderService orderService, PaymentService paymentService, EmailService emailService) {
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.emailService = emailService;
    }

    @Scheduled(initialDelay = 1, fixedDelay = 5, timeUnit = TimeUnit.MINUTES)
    @Transactional
    public void checkPendingOrders() {
        orderService.getPendingIdsBefore(LocalDateTime.now().minusMinutes(30)).forEach(this::check);
    }

    private void check(Long id) {
        try {
            Session session = paymentService.getSession(orderService.getOrder(id));

            if (paymentService.isPaid(session)) {
                // Le client a payé mais n'est pas revenu sur le site
                if (orderService.markPaid(id)) {
                    emailService.sendOrderMail(orderService.getOrder(id));
                }
            } else if (session == null || "expired".equals(session.getStatus())) {
                orderService.cancel(id);
            }
        } catch (StripeException e) {
            logger.error("Vérification impossible pour la commande {}", id, e);
        }
    }
}