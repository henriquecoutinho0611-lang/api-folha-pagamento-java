package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import com.example.CalculosTrabalhistas.DTO.CalculoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@org.springframework.stereotype.Service
public class SalarioLiquidoService {

    private final InssService inssService;
    private final IrrfService irrfService;
    private final CalculoService calculoService;
    private final FgtsService fgtsService;

    public SalarioLiquidoService(InssService inssService, IrrfService irrfService, CalculoService calculoService,
                                 FgtsService fgtsService) {

        this.inssService = inssService;
        this.irrfService = irrfService;
        this.calculoService = calculoService;
        this.fgtsService = fgtsService;
    }

    public CalculoResponse calcularSalarioLiquido(CalculoRequest dadosCalculo) {
        int diasTrabalhados = dadosCalculo.diasTrabalhados();

        if (diasTrabalhados <= 0 || diasTrabalhados > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A quantidade de dias trabalhados ou de férias deve estar entre 1 e 30.");
        }

        BigDecimal salarioProporcional = calculoService.calcularSalarioProporcional(dadosCalculo);
        BigDecimal salarioLiquidoAposInss = inssService.calcularSalarioAposInss(salarioProporcional);
        BigDecimal descontoInss = salarioProporcional.subtract(salarioLiquidoAposInss);
        BigDecimal descontoValeTransporte = dadosCalculo.descontarValeTransporte() ? salarioProporcional.multiply(new BigDecimal("0.06")) : BigDecimal.ZERO;
        BigDecimal descontoIrrf = irrfService.calcularDescontoIrrf(salarioLiquidoAposInss);

        if (descontoIrrf.compareTo(BigDecimal.ZERO) <= 0) {
            BigDecimal salarioLiquido = salarioLiquidoAposInss.subtract(descontoValeTransporte);
            BigDecimal totalDescontos = descontoInss.add(descontoValeTransporte);
            return  new CalculoResponse(calculoService.arredondarMoeda(salarioProporcional),
                    calculoService.arredondarMoeda(salarioLiquido), calculoService.arredondarMoeda(descontoInss),
                    calculoService.arredondarMoeda(descontoValeTransporte), BigDecimal.ZERO, BigDecimal.ZERO,
                    calculoService.arredondarMoeda(totalDescontos), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                    BigDecimal.ZERO, BigDecimal.ZERO, fgtsService.calcularDeposito(salarioProporcional),
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }
        if (descontoIrrf.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal salarioLiquido = salarioLiquidoAposInss.subtract(descontoValeTransporte).subtract(descontoIrrf);
            BigDecimal totalDescontos = descontoInss.add(descontoValeTransporte).add(descontoIrrf);
            return  new CalculoResponse(calculoService.arredondarMoeda(salarioProporcional),
                    calculoService.arredondarMoeda(salarioLiquido), calculoService.arredondarMoeda(descontoInss),
                    calculoService.arredondarMoeda(descontoValeTransporte), calculoService.arredondarMoeda(descontoIrrf),
                    BigDecimal.ZERO, calculoService.arredondarMoeda(totalDescontos), BigDecimal.ZERO,
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                    fgtsService.calcularDeposito(salarioProporcional), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        return null;
    }
}