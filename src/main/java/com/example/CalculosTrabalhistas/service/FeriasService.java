package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import com.example.CalculosTrabalhistas.DTO.CalculoResponse;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@org.springframework.stereotype.Service
public class FeriasService {


    private final InssService inssService;
    private final IrrfService irrfService;
    private final CalculoService calculoService;
    private final FgtsService fgtsService;

    public FeriasService(InssService inssService, IrrfService irrfService, CalculoService calculoService,
                         FgtsService fgtsService) {

        this.inssService = inssService;
        this.irrfService = irrfService;
        this.calculoService = calculoService;
        this.fgtsService = fgtsService;
    }

    public CalculoResponse calcularFerias(CalculoRequest dadosCalculo) {


        if (dadosCalculo.diasTrabalhados() < 1 || dadosCalculo.diasTrabalhados() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Os dias de férias devem estar entre 1 e 30.");
        }

        BigDecimal salarioProporcional = calculoService.calcularSalarioProporcional(dadosCalculo);
        BigDecimal totalFerias = calculoService.calcularFeriasComAdicional(salarioProporcional);
        BigDecimal salarioLiquidoAposInss = inssService.calcularSalarioAposInss(totalFerias);
        BigDecimal adicionalFerias = totalFerias.subtract(salarioProporcional);
        BigDecimal descontoIrrf = irrfService.calcularDescontoIrrf(salarioLiquidoAposInss);
        BigDecimal descontoInss = adicionalFerias.add(salarioProporcional).subtract(salarioLiquidoAposInss);

        if (descontoIrrf.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal salarioLiquido = salarioLiquidoAposInss.subtract(descontoIrrf);
            BigDecimal totalDescontos = descontoInss.add(descontoIrrf);
            return new CalculoResponse(calculoService.arredondarMoeda(salarioProporcional),
                    calculoService.arredondarMoeda(salarioLiquido), calculoService.arredondarMoeda(descontoInss),
                    BigDecimal.ZERO, calculoService.arredondarMoeda(descontoIrrf), BigDecimal.ZERO,
                    calculoService.arredondarMoeda(totalDescontos), calculoService.arredondarMoeda(adicionalFerias),
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                    fgtsService.calcularDeposito(salarioProporcional.add(adicionalFerias)),
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }
        return new CalculoResponse(calculoService.arredondarMoeda(salarioProporcional),
                calculoService.arredondarMoeda(salarioLiquidoAposInss),
                calculoService.arredondarMoeda(descontoInss),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                calculoService.arredondarMoeda(descontoInss),
                calculoService.arredondarMoeda(adicionalFerias), BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO,
                fgtsService.calcularDeposito(salarioProporcional.add(adicionalFerias)),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);

    }
}