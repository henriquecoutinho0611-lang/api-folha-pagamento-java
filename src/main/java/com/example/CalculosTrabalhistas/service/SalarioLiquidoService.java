package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import com.example.CalculosTrabalhistas.DTO.CalculoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

/**
 * Serviço responsável pelo cálculo do salário líquido mensal.
 */
@org.springframework.stereotype.Service
public class SalarioLiquidoService {

    /** Desconto máximo legal de 6% sobre o salário para vale-transporte. */
    private static final BigDecimal PERCENTUAL_VALE_TRANSPORTE = new BigDecimal("0.06");

    /** Teto máximo em reais para o desconto mensal de vale-transporte (condução). */
    private static final BigDecimal LIMITE_VALE_TRANSPORTE = new BigDecimal("300.00");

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

    /**
     * Calcula o salário líquido proporcional aos dias trabalhados, aplicando INSS,
     * vale-transporte (quando habilitado) e IRRF.
     */
    public CalculoResponse calcularSalarioLiquido(CalculoRequest dadosCalculo) {
        int diasTrabalhados = dadosCalculo.diasTrabalhados();
        if (diasTrabalhados <= 0 || diasTrabalhados > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A quantidade de dias trabalhados ou de férias deve estar entre 1 e 30.");
        }

        BigDecimal salarioProporcional = calculoService.calcularSalarioProporcional(dadosCalculo);
        BigDecimal salarioAposInss = inssService.calcularSalarioAposInss(salarioProporcional);
        BigDecimal descontoInss = salarioProporcional.subtract(salarioAposInss);
        BigDecimal descontoValeTransporte = dadosCalculo.descontarValeTransporte()
                ? salarioProporcional.multiply(PERCENTUAL_VALE_TRANSPORTE).min(LIMITE_VALE_TRANSPORTE)
                : BigDecimal.ZERO;
        BigDecimal descontoIrrf = irrfService.calcularDescontoIrrf(salarioAposInss);

        BigDecimal totalDescontos = descontoInss.add(descontoValeTransporte).add(descontoIrrf);
        BigDecimal salarioLiquido = salarioAposInss.subtract(descontoValeTransporte).subtract(descontoIrrf);

        return new CalculoResponse(
                calculoService.arredondarMoeda(salarioProporcional),
                calculoService.arredondarMoeda(salarioLiquido),
                calculoService.arredondarMoeda(descontoInss),
                calculoService.arredondarMoeda(descontoValeTransporte),
                calculoService.arredondarMoeda(descontoIrrf),
                calculoService.arredondarMoeda(totalDescontos),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                fgtsService.calcularDeposito(salarioProporcional),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );
    }
}