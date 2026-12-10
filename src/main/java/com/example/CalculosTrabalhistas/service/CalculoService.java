package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Serviço utilitário com operações matemáticas e proporcionais compartilhadas
 * entre os demais cálculos trabalhistas.
 */
@org.springframework.stereotype.Service
public class CalculoService {

    /** Salário base + 1/3 constitucional de férias (aproximado para 4 casas). */
    private static final BigDecimal MULTIPLICADOR_FERIAS = new BigDecimal("1.3333");
    private static final BigDecimal DIAS_MES_COMERCIAL = BigDecimal.valueOf(30);
    private static final BigDecimal MESES_ANO = BigDecimal.valueOf(12);
    private static final int ESCALA_MOEDA = 2;

    /** Trunca o valor monetário para duas casas decimais sem arredondar para cima. */
    public BigDecimal arredondarMoeda(BigDecimal valor) {
        return valor.setScale(ESCALA_MOEDA, RoundingMode.DOWN);
    }

    /** Aplica o adicional de 1/3 constitucional sobre a base de férias. */
    public BigDecimal calcularFeriasComAdicional(BigDecimal baseCalculo) {
        return arredondarMoeda(baseCalculo.multiply(MULTIPLICADOR_FERIAS));
    }

    /** Calcula férias proporcionais (meses/12) já acrescidas do terço constitucional. */
    public BigDecimal calcularFeriasProporcionais(BigDecimal salario, int meses) {
        return salario.multiply(BigDecimal.valueOf(meses))
                .multiply(MULTIPLICADOR_FERIAS)
                .divide(MESES_ANO, ESCALA_MOEDA, RoundingMode.DOWN);
    }

    /** Calcula o salário proporcional aos dias trabalhados considerando mês comercial de 30 dias. */
    public BigDecimal calcularSalarioProporcional(CalculoRequest dadosCalculo) {
        BigDecimal salarioBruto = dadosCalculo.salarioBruto();
        BigDecimal diasTrabalhados = BigDecimal.valueOf(dadosCalculo.diasTrabalhados());
        return salarioBruto.multiply(diasTrabalhados)
                .divide(DIAS_MES_COMERCIAL, ESCALA_MOEDA, RoundingMode.DOWN);
    }
}
