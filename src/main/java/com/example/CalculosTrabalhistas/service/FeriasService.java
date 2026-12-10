package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import com.example.CalculosTrabalhistas.DTO.CalculoResponse;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

/**
 * Serviço responsável pelo cálculo de férias proporcionais aos dias gozados,
 * acrescidas do terço constitucional e sujeitas a INSS e IRRF.
 */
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

    /**
     * Calcula o valor líquido das férias considerando os dias informados (1 a 30)
     * e o adicional constitucional de 1/3.
     */
    public CalculoResponse calcularFerias(CalculoRequest dadosCalculo) {
        if (dadosCalculo.diasTrabalhados() < 1 || dadosCalculo.diasTrabalhados() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Os dias de férias devem estar entre 1 e 30.");
        }

        BigDecimal salarioProporcional = calculoService.calcularSalarioProporcional(dadosCalculo);
        BigDecimal totalFerias = calculoService.calcularFeriasComAdicional(salarioProporcional);
        BigDecimal adicionalFerias = totalFerias.subtract(salarioProporcional);

        BigDecimal salarioAposInss = inssService.calcularSalarioAposInss(totalFerias);
        BigDecimal descontoInss = totalFerias.subtract(salarioAposInss);
        BigDecimal descontoIrrf = irrfService.calcularDescontoIrrf(salarioAposInss);

        BigDecimal salarioLiquido = salarioAposInss.subtract(descontoIrrf);
        BigDecimal totalDescontos = descontoInss.add(descontoIrrf);

        return new CalculoResponse(
                calculoService.arredondarMoeda(salarioProporcional),
                calculoService.arredondarMoeda(salarioLiquido),
                calculoService.arredondarMoeda(descontoInss),
                BigDecimal.ZERO,
                calculoService.arredondarMoeda(descontoIrrf),
                calculoService.arredondarMoeda(totalDescontos),
                calculoService.arredondarMoeda(adicionalFerias),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                fgtsService.calcularDeposito(totalFerias),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );
    }
}