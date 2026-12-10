package com.example.CalculosTrabalhistas.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
/**
 * Serviço responsável pelo cálculo do Imposto de Renda Retido na Fonte (IRRF)
 * considerando a tabela progressiva e a faixa de isenção/redução gradual.
 */
@Service
public class IrrfService {

    private static final BigDecimal LIMITE_FAIXA_1 = new BigDecimal("2428.80");
    private static final BigDecimal LIMITE_FAIXA_2 = new BigDecimal("2826.65");
    private static final BigDecimal LIMITE_FAIXA_3 = new BigDecimal("3751.05");
    private static final BigDecimal LIMITE_FAIXA_4 = new BigDecimal("4664.68");

    private static final BigDecimal LIMITE_ISENCAO_TOTAL = new BigDecimal("5000.00");
    private static final BigDecimal LIMITE_REDUCAO_GRADUAL = new BigDecimal("7350.00");
    private static final BigDecimal CONSTANTE_REDUCAO = new BigDecimal("978.62");
    private static final BigDecimal FATOR_REDUCAO = new BigDecimal("0.133145");

    /**
     * Calcula o desconto do IRRF sobre a base tributável (salário após INSS).
     */
    public BigDecimal calcularDescontoIrrf(BigDecimal baseCalculo) {
        BigDecimal valorImposto = calcularImpostoTabelaProgressiva(baseCalculo);

        // Regra de isenção total para bases até R$ 5.000,00
        if (baseCalculo.compareTo(LIMITE_ISENCAO_TOTAL) <= 0) {
            valorImposto = BigDecimal.ZERO;
        }

        // Regra de redução gradual entre R$ 5.000,01 e R$ 7.350,00
        if (baseCalculo.compareTo(LIMITE_REDUCAO_GRADUAL) <= 0) {
            BigDecimal reducaoIrrf = CONSTANTE_REDUCAO
                    .subtract(FATOR_REDUCAO.multiply(baseCalculo));
            valorImposto = valorImposto.subtract(reducaoIrrf);
        }

        return valorImposto.max(BigDecimal.ZERO).setScale(2, RoundingMode.DOWN);
    }

    private BigDecimal calcularImpostoTabelaProgressiva(BigDecimal baseCalculo) {
        if (baseCalculo.compareTo(LIMITE_FAIXA_1) <= 0) {
            return BigDecimal.ZERO;
        }
        if (baseCalculo.compareTo(LIMITE_FAIXA_2) <= 0) {
            return baseCalculo.multiply(new BigDecimal("0.075")).subtract(new BigDecimal("182.16"));
        }
        if (baseCalculo.compareTo(LIMITE_FAIXA_3) <= 0) {
            return baseCalculo.multiply(new BigDecimal("0.15")).subtract(new BigDecimal("394.16"));
        }
        if (baseCalculo.compareTo(LIMITE_FAIXA_4) <= 0) {
            return baseCalculo.multiply(new BigDecimal("0.225")).subtract(new BigDecimal("675.49"));
        }
        return baseCalculo.multiply(new BigDecimal("0.275")).subtract(new BigDecimal("908.73"));
    }
}
