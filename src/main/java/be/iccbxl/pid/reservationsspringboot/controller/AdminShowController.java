package be.iccbxl.pid.reservationsspringboot.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import be.iccbxl.pid.reservationsspringboot.service.ShowExportService;

@Controller
public class AdminShowController {

    private final ShowExportService exportService;

    public AdminShowController(ShowExportService exportService) {
        this.exportService = exportService;
    }

    @GetMapping("/admin/shows/export")
    public ResponseEntity<byte[]> export() {
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("spectacles.csv").build().toString())
                .body(exportService.toCsv().getBytes(StandardCharsets.UTF_8));
    }
}