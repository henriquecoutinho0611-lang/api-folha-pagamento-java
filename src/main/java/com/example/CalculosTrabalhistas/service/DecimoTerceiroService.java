package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import com.example.CalculosTrabalhistas.DTO.CalculoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;

@org.springframework.stereotype.Service
public class DecimoTerceiroService {


    private final InssService inssService;
    private final IrrfService irrfService;
    private final CalculoService calculoService;
    private final FgtsService fgtsService;

    public DecimoTerceiroService(InssService inssService, IrrfService irrfService, CalculoService calculoService,
                                 FgtsService fgtsService) {

        this.inssService = inssService;
        this.irrfService = irrfService;
        this.calculoService = calculoService;
        this.fgtsService = fgtsService;
    }

    public CalculoResponse calcularDecimoTerceiro(CalculoRequest dadosCalculo) {



        if (dadosCalculo.mesesTrabalhados() < 1 || dadosCalculo.mesesTrabalhados() > 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Os meses trabalhados devem estar entre 1 e 12.");
        }

        BigDecimal salarioBruto = dadosCalculo.salarioBruto();
        BigDecimal salarioBrutoDecimoTerceiro = salarioBruto.multiply(BigDecimal.valueOf(dadosCalculo.mesesTrabalhados()))
                .divide(BigDecimal.valueOf(12), 2, RoundingMode.DOWN);
        BigDecimal salarioLiquidoAposInss = inssService.calcularSalarioAposInss(salarioBrutoDecimoTerceiro);
        BigDecimal descontoInss = salarioBrutoDecimoTerceiro.subtract(salarioLiquidoAposInss);
        BigDecimal descontoIrrf = irrfService.calcularDescontoIrrf(salarioLiquidoAposInss);

        if (descontoIrrf.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal salarioLiquido = salarioLiquidoAposInss.subtract(descontoIrrf);
            BigDecimal totalDescontos = descontoInss.add(descontoIrrf);
            return  new CalculoResponse(calculoService.arredondarMoeda(salarioBrutoDecimoTerceiro),
                    calculoService.arredondarMoeda(salarioLiquido),
                    calculoService.arredondarMoeda(descontoInss),
                    BigDecimal.ZERO,
                    calculoService.arredondarMoeda(descontoIrrf),
                    BigDecimal.ZERO,
                    calculoService.arredondarMoeda(totalDescontos),
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                    BigDecimal.ZERO, fgtsService.calcularDeposito(salarioBrutoDecimoTerceiro),
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        return  new CalculoResponse(calculoService.arredondarMoeda(salarioBrutoDecimoTerceiro),
                calculoService.arredondarMoeda(salarioLiquidoAposInss),
                calculoService.arredondarMoeda(descontoInss),
                BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO,
                calculoService.arredondarMoeda(descontoInss),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, fgtsService.calcularDeposito(salarioBrutoDecimoTerceiro),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }
}