package br.com.financecontrol.comum.service;

import org.springframework.stereotype.Service;

@Service
public class HealthService implements IHealthService {

    @Override
    public String check() {
        return "FinanceControl API está funcionando!";
    }
}