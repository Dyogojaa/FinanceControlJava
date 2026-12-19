
package br.com.financecontrol.dashboard.controller;

import br.com.financecontrol.dashboard.dto.DashboardRespostaDTO;
import br.com.financecontrol.dashboard.service.IDashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final IDashboardService dashboardService;

    public DashboardController(IDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardRespostaDTO obterResumo() {
        return dashboardService.obterResumo();
    }
}
