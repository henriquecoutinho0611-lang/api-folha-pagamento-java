package com.example.CalculosTrabalhistas.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Serviço responsável pelo cálculo progressivo da contribuição ao INSS.
 */
@Service
public class InssService {

    /**
     * Cada faixa guarda o teto salarial e o fator líquido (1 - alíquota)
     * aplicado sobre a parcela do salário dentro daquela faixa.
     */
    private record FaixaInss(BigDecimal limiteSuperior, BigDecimal fatorLiquido) {}

    private static final List<FaixaInss> FAIXAS_PROGRESSIVAS = List.of(
            new FaixaInss(new BigDecimal("1621.00"), new BigDecimal("0.925")), // Faixa 1: 7,5%
            new FaixaInss(new BigDecimal("2902.84"), new BigDecimal("0.91")),  // Faixa 2: 9,0%
            new FaixaInss(new BigDecimal("4354.27"), new BigDecimal("0.88")),  // Faixa 3: 12,0%
            new FaixaInss(new BigDecimal("8475.55"), new BigDecimal("0.86"))   // Faixa 4: 14,0%
    );

    private static final BigDecimal TETO_SALARIAL = new BigDecimal("8475.55");
    private static final BigDecimal TETO_DESCONTO_INSS = new BigDecimal("988.09");

    /**
     * Retorna o valor do salário após a dedução progressiva do INSS.
     * Salários acima do teto sofrem apenas o desconto máximo fixo.
     */
    public BigDecimal calcularSalarioAposInss(BigDecimal salarioBase) {
        if (salarioBase.compareTo(TETO_SALARIAL) > 0) {
            return salarioBase.subtract(TETO_DESCONTO_INSS);
        }

        BigDecimal salarioLiquido = BigDecimal.ZERO;
        BigDecimal limiteAnterior = BigDecimal.ZERO;

        for (FaixaInss faixa : FAIXAS_PROGRESSIVAS) {
            if (salarioBase.compareTo(faixa.limiteSuperior()) <= 0) {
                BigDecimal parcelaNaFaixa = salarioBase.subtract(limiteAnterior);
                return salarioLiquido.add(parcelaNaFaixa.multiply(faixa.fatorLiquido()));
            }

            BigDecimal larguraDaFaixa = faixa.limiteSuperior().subtract(limiteAnterior);
            salarioLiquido = salarioLiquido.add(larguraDaFaixa.multiply(faixa.fatorLiquido()));
            limiteAnterior = faixa.limiteSuperior();
        }

        return salarioBase.subtract(TETO_DESCONTO_INSS);
    }
}
