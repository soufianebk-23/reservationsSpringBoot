package be.iccbxl.pid.reservationsspringboot.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.param.checkout.SessionCreateParams;

import be.iccbxl.pid.reservationsspringboot.model.CustomerOrder;
import be.iccbxl.pid.reservationsspringboot.model.OrderItem;
import java.time.Duration;
import java.time.Instant;

@Service
public class PaymentService {

    private final RequestOptions options;
    private final String frontendUrl;

    public PaymentService(@Value("${stripe.secret-key}") String secretKey,
                          @Value("${spring.application.frontend-url}") String frontendUrl) {
        this.options = RequestOptions.builder().setApiKey(secretKey).build();
        this.frontendUrl = frontendUrl;
    }

    public Session createSession(CustomerOrder order) throws StripeException {
        String orderUrl = frontendUrl + "/orders/" + order.getId();

        SessionCreateParams.Builder params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setExpiresAt(Instant.now().plus(Duration.ofMinutes(31)).getEpochSecond())
                .setCustomerEmail(order.getUser().getEmail())
                .setClientReferenceId(order.getId().toString())
                .setSuccessUrl(orderUrl + "/success")
                .setCancelUrl(orderUrl + "/cancel");

        order.getItems().forEach(item -> params.addLineItem(toLineItem(item)));

        return Session.create(params.build(), options);
    }

    public Session getSession(CustomerOrder order) throws StripeException {
        return order.getStripeSessionId() == null ? null
                : Session.retrieve(order.getStripeSessionId(), options);
    }

    public boolean isPaid(Session session) {
        return session != null && "paid".equals(session.getPaymentStatus());
    }

    // Stripe attend le prix en centimes : 9,00 € = 900
    private SessionCreateParams.LineItem toLineItem(OrderItem item) {
        return SessionCreateParams.LineItem.builder()
                .setQuantity((long) item.getPlaces())
                .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                        .setCurrency("eur")
                        .setUnitAmount(item.getUnitPrice().movePointRight(2).longValueExact())
                        .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                .setName(item.getRepresentation().getShow().getTitle())
                                .build())
                        .build())
                .build();
    }
}