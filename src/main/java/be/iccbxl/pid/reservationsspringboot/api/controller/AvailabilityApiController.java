package be.iccbxl.pid.reservationsspringboot.api.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/availability")
@Tag(name = "Inscription", description = "Vérifications du formulaire d'inscription")
public class AvailabilityApiController {

    private final UserRepository userRepository;

    public AvailabilityApiController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Operation(summary = "Vérifier si un login est disponible")
    @GetMapping("/login")
    public Map<String, Boolean> login(@RequestParam String value) {
        return Map.of("available", !userRepository.existsByLogin(value.trim()));
    }

    @Operation(summary = "Vérifier si un email est disponible")
    @GetMapping("/email")
    public Map<String, Boolean> email(@RequestParam String value) {
        return Map.of("available", !userRepository.existsByEmail(value.trim()));
    }
}