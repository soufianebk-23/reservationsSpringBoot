package be.iccbxl.pid.reservationsspringboot.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DeliveryMethod {
    EMAIL("Par email"),
    PICKUP("Retrait au guichet");

    private final String label;
}