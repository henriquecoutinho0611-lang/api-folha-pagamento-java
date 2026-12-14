package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import com.example.CalculosTrabalhistas.DTO.CalculoResponse;
import com.example.CalculosTrabalhistas.service.FgtsService.ResumoFgtsRescisao;
import com.example.CalculosTrabalhistas.service.VerbasRescisoriasService.VerbasRescisorias;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Orquestrador do cálculo de rescisão contratual: coordena validação,
 * apuração das verbas, descontos legais (INSS/IRRF) e projeção do FGTS.
 */
@Service
public class RecisaoService {

    private final ValidadorRescisaoService validadorRescisaoService;
    private final VerbasRescisoriasService verbasRescisoriasService;
    private final InssService inssService;
    private final IrrfService irrfService;
    private final CalculoService calculoService;
    private final FgtsService fgtsService;

    public RecisaoService(
            ValidadorRescisaoService validadorRescisaoService,
            VerbasRescisoriasService verbasRescisoriasService,
            InssService inssService,
            IrrfService irrfService,
            CalculoService calculoService,
            FgtsService fgtsService) {
        this.validadorRescisaoService = validadorRescisaoService;
        this.verbasRescisoriasService = verbasRescisoriasService;
        this.inssService = inssService;
        this.irrfService = irrfService;
        this.calculoService = calculoService;
        this.fgtsService = fgtsService;
    }

    /**
     * Executa o fluxo completo do cálculo de rescisão e retorna o demonstrativo consolidado.
     */
    public CalculoResponse calcularRecisao(CalculoRequest dados) {
        validadorRescisaoService.validar(dados);

        VerbasRescisorias verbas = verbasRescisoriasService.calcular(dados);

        // O aviso-prévio indenizado não integra a base de cálculo de INSS e IRRF.
        BigDecimal baseInssIrrf = verbas.totalBruto().subtract(verbas.avisoIndenizado());
        BigDecimal salarioAposInss = inssService.calcularSalarioAposInss(baseInssIrrf);
        BigDecimal descontoInss = baseInssIrrf.subtract(salarioAposInss);
        BigDecimal descontoIrrf = irrfService.calcularDescontoIrrf(salarioAposInss);
        BigDecimal totalDescontos = descontoInss.add(descontoIrrf);
        BigDecimal salarioLiquido = verbas.totalBruto().subtract(totalDescontos);

        BigDecimal baseDepositoFgts = verbas.saldoSalario()
                .add(verbas.decimoTerceiro())
                .add(verbas.avisoIndenizado());
        ResumoFgtsRescisao fgts = fgtsService.calcularResumoRescisao(
                baseDepositoFgts, dados.saldoFgts(), dados.motivoDemissao());

        return new CalculoResponse(
                calculoService.arredondarMoeda(verbas.totalBruto()),
                calculoService.arredondarMoeda(salarioLiquido),
                calculoService.arredondarMoeda(descontoInss),
                BigDecimal.ZERO,
                calculoService.arredondarMoeda(descontoIrrf),
                calculoService.arredondarMoeda(totalDescontos),
                calculoService.arredondarMoeda(verbas.feriasVencidas()),
                calculoService.arredondarMoeda(verbas.avisoIndenizado()),
                calculoService.arredondarMoeda(verbas.feriasProporcionais()),
                calculoService.arredondarMoeda(verbas.saldoSalario()),
                calculoService.arredondarMoeda(verbas.decimoTerceiro()),
                fgts.deposito(),
                calculoService.arredondarMoeda(fgts.saldoInformado()),
                calculoService.arredondarMoeda(fgts.multa()),
                calculoService.arredondarMoeda(fgts.total())
        );
    }
}
