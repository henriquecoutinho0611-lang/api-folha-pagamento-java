package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;

@org.springframework.stereotype.Service
public class CalculoService {
    private static final BigDecimal MULTIPLICADOR_FERIAS = new BigDecimal("1.3333");


    public BigDecimal arredondarMoeda(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.DOWN);
    }

    public BigDecimal calcularFeriasComAdicional(BigDecimal baseCalculo) {
        return baseCalculo.multiply(MULTIPLICADOR_FERIAS).setScale(2, RoundingMode.DOWN);
    }

    public BigDecimal calcularFeriasProporcionais(BigDecimal salario, int meses) {
        return salario.multiply(BigDecimal.valueOf(meses))
                .multiply(MULTIPLICADOR_FERIAS)
                .divide(BigDecimal.valueOf(12), 2, RoundingMode.DOWN);
    }

    public BigDecimal calcularSalarioProporcional(CalculoRequest dadosCalculo) {
        BigDecimal salarioBruto = dadosCalculo.salarioBruto();
        BigDecimal diasTrabalhados = BigDecimal.valueOf(dadosCalculo.diasTrabalhados());
        return salarioBruto.multiply(diasTrabalhados)
                .divide(BigDecimal.valueOf(30), 2, RoundingMode.DOWN);
    }

}
