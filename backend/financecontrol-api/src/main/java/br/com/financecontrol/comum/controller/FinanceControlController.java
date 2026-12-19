
package br.com.financecontrol.comum.controller;

import br.com.financecontrol.comum.service.IHealthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FinanceControlController {

    private final IHealthService healthService;

    public FinanceControlController(IHealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping("/api/health")
    public String health() {
        return healthService.check();
    }
}
