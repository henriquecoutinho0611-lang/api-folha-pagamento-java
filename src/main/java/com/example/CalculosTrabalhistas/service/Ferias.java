package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.EmpregadoRequest;
import com.example.CalculosTrabalhistas.DTO.EmpregadoResponse;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@org.springframework.stereotype.Service
public class Ferias  {

    private final Inss inss;
    private final Irrf irrf;
    private final Service calculos;

    public Ferias(Inss inss, Irrf irrf, Service calculos) {

        this.inss = inss;
        this.irrf = irrf;
        this.calculos = calculos;
    }

    public EmpregadoResponse ferias(EmpregadoRequest requisicao ) {

        int diasTrabalhados = requisicao.diasTrabalhados();

        if (diasTrabalhados < 1 || diasTrabalhados > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Os dias de férias devem estar entre 1 e 30.");
        }

        BigDecimal salarioProporcional = calculos.salarioDeduzido(requisicao);
        BigDecimal salarioFeriasBruto = salarioProporcional.multiply(new BigDecimal("1.33333"));
        BigDecimal salarioAposInss = inss.faixaInss(salarioFeriasBruto);
        BigDecimal descontoInss = salarioFeriasBruto.subtract(salarioAposInss);
        BigDecimal adicionalFerias = salarioProporcional.multiply(new BigDecimal("0.33333"));
        BigDecimal descontoIrrf = irrf.faixaIRRF(salarioAposInss);

        if (descontoIrrf.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal salarioLiquido = salarioAposInss.subtract(descontoIrrf);
            BigDecimal descontoTotal = descontoInss.add(descontoIrrf);
            return new EmpregadoResponse(calculos.arredondar(salarioProporcional),
                    calculos.arredondar(salarioLiquido), calculos.arredondar(descontoInss),
                    BigDecimal.ZERO, calculos.arredondar(descontoIrrf), BigDecimal.ZERO,
                    calculos.arredondar(descontoTotal), calculos.arredondar(adicionalFerias));
        }
        return new EmpregadoResponse(calculos.arredondar(salarioProporcional),
                calculos.arredondar(salarioAposInss), calculos.arredondar(descontoInss),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                calculos.arredondar(descontoInss), calculos.arredondar(adicionalFerias));
    }
}