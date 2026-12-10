package com.example.CalculosTrabalhistas.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Serviço responsável pelo cálculo de depósito mensal e multa rescisória do FGTS.
 */
@Service
public class FgtsService {

    private static final BigDecimal ALIQUOTA_DEPOSITO = new BigDecimal("0.08");
    private static final BigDecimal ALIQUOTA_MULTA_SEM_JUSTA_CAUSA = new BigDecimal("0.40");
    private static final BigDecimal ALIQUOTA_MULTA_ACORDO = new BigDecimal("0.20");

    /** Agrupa os valores de FGTS apurados na rescisão. */
    public record ResumoFgtsRescisao(
            BigDecimal deposito,
            BigDecimal saldoInformado,
            BigDecimal multa,
            BigDecimal total
    ) {}

    /** Calcula o depósito mensal de 8% sobre a base salarial informada. */
    public BigDecimal calcularDeposito(BigDecimal baseCalculo) {
        return baseCalculo.multiply(ALIQUOTA_DEPOSITO).setScale(2, RoundingMode.DOWN);
    }

    /** Calcula a multa rescisória sobre o saldo do FGTS conforme o motivo da demissão. */
    public BigDecimal calcularMulta(BigDecimal saldoFgts, String motivoDemissao) {
        BigDecimal aliquota = aliquotaMulta(motivoDemissao);
        return saldoFgts.multiply(aliquota).setScale(2, RoundingMode.DOWN);
    }

    /** Calcula depósito rescisório, multa e saldo total projetado do FGTS na rescisão. */
    public ResumoFgtsRescisao calcularResumoRescisao(
            BigDecimal baseDeposito, BigDecimal saldoInformado, String motivoDemissao) {
        BigDecimal deposito = calcularDeposito(baseDeposito);
        BigDecimal saldo = saldoInformado == null ? BigDecimal.ZERO : saldoInformado;
        BigDecimal baseMulta = saldo.add(deposito);
        BigDecimal multa = calcularMulta(baseMulta, motivoDemissao);
        BigDecimal total = baseMulta.add(multa);

        return new ResumoFgtsRescisao(deposito, saldo, multa, total);
    }

    // Demissão sem justa causa gera multa de 40%; acordo mútuo gera 20%; demais casos são isentos.
    private BigDecimal aliquotaMulta(String motivoDemissao) {
        if (motivoDemissao == null) {
            return BigDecimal.ZERO;
        }

        String motivo = motivoDemissao.trim()
                .toUpperCase()
                .replace("-", "_")
                .replace(" ", "_");

        return switch (motivo) {
            case "SEM_JUSTA_CAUSA" -> ALIQUOTA_MULTA_SEM_JUSTA_CAUSA;
            case "ACORDO_MUTUAL" -> ALIQUOTA_MULTA_ACORDO;
            default -> BigDecimal.ZERO;
        };
    }
}
