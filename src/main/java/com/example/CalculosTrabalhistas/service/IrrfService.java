package com.example.CalculosTrabalhistas.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
@Service
public class IrrfService {

    public BigDecimal calcularDescontoIrrf(BigDecimal baseCalculo) {
        BigDecimal valorImposto = BigDecimal.ZERO;

        BigDecimal limiteFaixa1 = new BigDecimal("2428.80");
        BigDecimal limiteFaixa2 = new BigDecimal("2826.65");
        BigDecimal limiteFaixa3 = new BigDecimal("3751.05");
        BigDecimal limiteFaixa4 = new BigDecimal("4664.68");

        if (baseCalculo.compareTo(limiteFaixa1) <= 0) {
            valorImposto = BigDecimal.ZERO;

        } else if (baseCalculo.compareTo(limiteFaixa2) <= 0) {
            valorImposto = baseCalculo.multiply(new BigDecimal("0.075"))
                    .subtract(new BigDecimal("182.16"));

        } else if (baseCalculo.compareTo(limiteFaixa3) <= 0) {
            valorImposto = baseCalculo.multiply(new BigDecimal("0.15"))
                    .subtract(new BigDecimal("394.16"));

        } else if (baseCalculo.compareTo(limiteFaixa4) <= 0) {
            valorImposto = baseCalculo.multiply(new BigDecimal("0.225"))
                    .subtract(new BigDecimal("675.49"));

        } else if (baseCalculo.compareTo(limiteFaixa4) > 0) {
            valorImposto = baseCalculo.multiply(new BigDecimal("0.275"))
                    .subtract(new BigDecimal("908.73"));
        }

        if (baseCalculo.compareTo(new BigDecimal("5000.00")) <= 0) {
            valorImposto = BigDecimal.ZERO;
        }
        if (baseCalculo.compareTo(new BigDecimal("7350.00")) <= 0) {
            BigDecimal reducaoIrrf = new BigDecimal("978.62")
                    .subtract(new BigDecimal("0.133145").multiply(baseCalculo));
            valorImposto = valorImposto.subtract(reducaoIrrf);
        }

        return valorImposto.max(BigDecimal.ZERO).setScale(2, RoundingMode.DOWN);
    }
}
