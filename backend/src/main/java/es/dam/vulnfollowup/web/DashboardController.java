package es.dam.vulnfollowup.web;

import es.dam.vulnfollowup.dto.DashboardSummary;
import es.dam.vulnfollowup.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Devuelve el resumen del dashboard. Lo pueden ver los tres roles
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public DashboardSummary summary() {
        return service.summary();
    }
}
