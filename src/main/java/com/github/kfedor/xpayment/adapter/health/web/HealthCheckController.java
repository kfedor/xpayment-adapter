package com.github.kfedor.xpayment.adapter.health.web;

import com.github.kfedor.xpayment.adapter.health.model.HealthSnapshot;
import com.github.kfedor.xpayment.adapter.health.model.Status;
import com.github.kfedor.xpayment.adapter.health.service.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/status")
public class HealthCheckController {

    private static final HttpStatus STATUS_OK = HttpStatus.OK;
    private static final HttpStatus STATUS_FAILED_DEPENDENCY = HttpStatus.FAILED_DEPENDENCY;
    private static final HttpStatus STATUS_SERVICE_UNAVAILABLE = HttpStatus.SERVICE_UNAVAILABLE;
    private static final HttpStatus STATUS_INTERNAL_ERROR = HttpStatus.INTERNAL_SERVER_ERROR;
    private final HealthService healthService;

    @GetMapping
    public ResponseEntity<HealthSnapshot> getHealthStatus() {
        try {
            return healthService.currentStatus()
                    .map(snapshot -> {
                        HttpStatus code = (snapshot.statusDetails().status() == Status.UP)
                                ? STATUS_OK
                                : STATUS_FAILED_DEPENDENCY;
                        return new ResponseEntity<>(snapshot, code);
                    })
                    .orElseGet(() -> ResponseEntity.status(STATUS_SERVICE_UNAVAILABLE).build());
        } catch (Exception e) {
            return ResponseEntity.status(STATUS_INTERNAL_ERROR).build();
        }
    }
}
