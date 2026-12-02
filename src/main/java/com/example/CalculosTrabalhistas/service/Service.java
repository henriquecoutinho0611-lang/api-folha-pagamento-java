package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.EmpregadoRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;

@org.springframework.stereotype.Service
public class Service {



    public BigDecimal arredondar(BigDecimal valorParaArredondar) {
        return valorParaArredondar.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal salarioDeduzido(EmpregadoRequest empregadoRequest) {
        BigDecimal salarioBruto = empregadoRequest.salario();
        BigDecimal diasTrabalhados = BigDecimal.valueOf(empregadoRequest.diasTrabalhados());
        return salarioBruto.multiply(diasTrabalhados)
                .divide(BigDecimal.valueOf(30), 2, RoundingMode.HALF_UP);
    }

}

