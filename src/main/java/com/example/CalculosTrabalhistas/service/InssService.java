package com.example.CalculosTrabalhistas.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
@Service
public class InssService {

    public BigDecimal calcularSalarioAposInss(BigDecimal salarioBase) {
        BigDecimal limiteFaixa1 = new BigDecimal("1621.00");
        BigDecimal limiteFaixa2 = new BigDecimal("2902.84");
        BigDecimal limiteFaixa3 = new BigDecimal("4354.27");
        BigDecimal limiteFaixa4 = new BigDecimal("8475.55");

        BigDecimal aliquotaFaixa1 = new BigDecimal("0.925");
        BigDecimal aliquotaFaixa2 = new BigDecimal("0.91");
        BigDecimal aliquotaFaixa3 = new BigDecimal("0.88");
        BigDecimal aliquotaFaixa4 = new BigDecimal("0.86");

        if (salarioBase.compareTo(limiteFaixa1) <= 0) {
            return salarioBase.multiply(aliquotaFaixa1);
        }
        if (salarioBase.compareTo(limiteFaixa2) <= 0) {
            return limiteFaixa1.multiply(aliquotaFaixa1).add(salarioBase.subtract(limiteFaixa1)
                    .multiply(aliquotaFaixa2));
        }
        if (salarioBase.compareTo(limiteFaixa3) <= 0) {

            return limiteFaixa1.multiply(aliquotaFaixa1)
                    .add(limiteFaixa2.subtract(limiteFaixa1).multiply(aliquotaFaixa2))
                    .add(salarioBase.subtract(limiteFaixa2).multiply(aliquotaFaixa3));
        }
        if (salarioBase.compareTo(limiteFaixa4) <= 0) {
            return limiteFaixa1.multiply(aliquotaFaixa1)
                    .add(limiteFaixa2.subtract(limiteFaixa1).multiply(aliquotaFaixa2))
                    .add(limiteFaixa3.subtract(limiteFaixa2).multiply(aliquotaFaixa3))
                    .add(salarioBase.subtract(limiteFaixa3).multiply(aliquotaFaixa4));
        }

        if (salarioBase.compareTo(limiteFaixa4) > 0) {
            return salarioBase.subtract(new BigDecimal("988.09"));
        }
        return null;
    }
}
