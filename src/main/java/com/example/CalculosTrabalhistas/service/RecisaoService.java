package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import com.example.CalculosTrabalhistas.DTO.CalculoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

@Service
public class RecisaoService {
    private final InssService inssService;
    private final IrrfService irrfService;
    private final CalculoService calculoService;
    private final FgtsService fgtsService;

    public RecisaoService(InssService inssService, IrrfService irrfService, CalculoService calculoService,
                          FgtsService fgtsService) {
        this.inssService = inssService;
        this.irrfService = irrfService;
        this.calculoService = calculoService;
        this.fgtsService = fgtsService;
    }

    public CalculoResponse calcularRecisao(CalculoRequest dados) {
        validarDados(dados);

        BigDecimal salario = dados.salarioBruto();
        BigDecimal diasNoDesligamento = BigDecimal.valueOf(
                Math.min(dados.dataDesligamento().getDayOfMonth(), 30));
        BigDecimal saldoSalario = salario.multiply(diasNoDesligamento)
                .divide(BigDecimal.valueOf(30), 2, RoundingMode.DOWN);
        LocalDate inicioAnoDesligamento = LocalDate.of(dados.dataDesligamento().getYear(), 1, 1);
        LocalDate inicioVinculoNoAno = dados.dataAdmissao().isAfter(inicioAnoDesligamento)
                ? dados.dataAdmissao()
                : inicioAnoDesligamento;
        int mesesDecimoTerceiro = contarMesesComMinimoDe15Dias(
                inicioVinculoNoAno, dados.dataDesligamento());
        BigDecimal decimoTerceiro = salario.multiply(BigDecimal.valueOf(mesesDecimoTerceiro))
                .divide(BigDecimal.valueOf(12), 2, RoundingMode.DOWN);
        boolean periodoAquisitivoCompleto = !dados.dataDesligamento().isBefore(dados.dataAdmissao().plusYears(1));
        BigDecimal feriasVencidas = dados.feriasVencidas() && periodoAquisitivoCompleto
                ? calculoService.calcularFeriasComAdicional(salario)
                : BigDecimal.ZERO;
        int mesesFeriasProporcionais = contarMesesFeriasProporcionais(
                dados.dataAdmissao(), dados.dataDesligamento());
        BigDecimal feriasPopocional = calculoService.calcularFeriasProporcionais(
                salario, mesesFeriasProporcionais);
        BigDecimal avisoIndenizado = incluiAvisoIndenizado(dados.motivoDenisao())
                ? salario
                : BigDecimal.ZERO;

        BigDecimal salarioBruto = saldoSalario.add(decimoTerceiro)
                .add(feriasVencidas).add(avisoIndenizado).add(feriasPopocional);
        BigDecimal baseInssIrrf = salarioBruto.subtract(avisoIndenizado);
        BigDecimal salarioAposInss = inssService.calcularSalarioAposInss(baseInssIrrf);
        BigDecimal descontoInss = baseInssIrrf.subtract(salarioAposInss);
        BigDecimal descontoIrrf = irrfService.calcularDescontoIrrf(salarioAposInss);
        BigDecimal salarioLiquido = salarioBruto.subtract(descontoInss).subtract(descontoIrrf);
        BigDecimal totalDescontos = descontoInss.add(descontoIrrf);
        BigDecimal depositoFgts = fgtsService.calcularDeposito(saldoSalario.add(decimoTerceiro).add(avisoIndenizado));
        BigDecimal saldoFgts = dados.saldoFgts() == null ? BigDecimal.ZERO : dados.saldoFgts();
        BigDecimal baseMultaFgts = saldoFgts.add(depositoFgts);
        BigDecimal multaFgts = fgtsService.calcularMulta(baseMultaFgts, dados.motivoDenisao());
        BigDecimal totalFgtsRescisao = baseMultaFgts.add(multaFgts);

        return new CalculoResponse(
                calculoService.arredondarMoeda(salarioBruto),
                calculoService.arredondarMoeda(salarioLiquido),
                calculoService.arredondarMoeda(descontoInss),
                BigDecimal.ZERO,
                calculoService.arredondarMoeda(descontoIrrf),
                BigDecimal.ZERO,
                calculoService.arredondarMoeda(totalDescontos),
                calculoService.arredondarMoeda(feriasVencidas),
                calculoService.arredondarMoeda(avisoIndenizado),
                calculoService.arredondarMoeda(feriasPopocional),
                calculoService.arredondarMoeda(saldoSalario),
                calculoService.arredondarMoeda(decimoTerceiro),
                depositoFgts,
                calculoService.arredondarMoeda(saldoFgts),
                calculoService.arredondarMoeda(multaFgts),
                calculoService.arredondarMoeda(totalFgtsRescisao)
        );
    }

    private void validarDados(CalculoRequest dados) {
        if (dados == null || dados.salarioBruto() == null ||
                dados.salarioBruto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe um salario bruto valido.");
        }
        if (dados.saldoFgts() != null && dados.saldoFgts().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O saldo do FGTS não pode ser negativo.");
        }
        if (dados.dataAdmissao() == null || dados.dataDesligamento() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe as datas de admissão e desligamento.");
        }
        if (dados.dataDesligamento().isBefore(dados.dataAdmissao())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A data de desligamento não pode ser anterior à data de admissão.");
        }
        if (dados.feriasVencidas()
                && dados.dataDesligamento().isBefore(dados.dataAdmissao().plusYears(1))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Férias vencidas só podem ser informadas após completar 12 meses de contrato.");
        }
    }

    private int contarMesesComMinimoDe15Dias(LocalDate inicio, LocalDate fim) {
        if (inicio.isAfter(fim)) {
            return 0;
        }
        int meses = 0;
        YearMonth mesAtual = YearMonth.from(inicio);
        YearMonth ultimoMes = YearMonth.from(fim);

        while (!mesAtual.isAfter(ultimoMes)) {
            LocalDate inicioMes = mesAtual.atDay(1);
            LocalDate fimMes = mesAtual.atEndOfMonth();
            LocalDate inicioVinculoNoMes = inicio.isAfter(inicioMes) ? inicio : inicioMes;
            LocalDate fimVinculoNoMes = fim.isBefore(fimMes) ? fim : fimMes;
            long diasNoMes = ChronoUnit.DAYS.between(inicioVinculoNoMes, fimVinculoNoMes) + 1;
            if (diasNoMes >= 15) {
                meses++;
            }
            mesAtual = mesAtual.plusMonths(1);
        }
        return meses;
    }

    private int contarMesesFeriasProporcionais(LocalDate dataAdmissao, LocalDate dataDesligamento) {
        long anosCompletos = ChronoUnit.YEARS.between(dataAdmissao, dataDesligamento);
        LocalDate inicioPeriodoAquisitivo = dataAdmissao.plusYears(anosCompletos);
        long mesesCompletos = ChronoUnit.MONTHS.between(inicioPeriodoAquisitivo, dataDesligamento);
        LocalDate inicioFracao = inicioPeriodoAquisitivo.plusMonths(mesesCompletos);
        long diasFracao = ChronoUnit.DAYS.between(inicioFracao, dataDesligamento) + 1;

        if (diasFracao >= 15) {
            mesesCompletos++;
        }
        return Math.toIntExact(mesesCompletos);
    }

    private boolean incluiAvisoIndenizado(String motivo) {
        if (motivo == null) {
            return false;
        }

        String normalizado = motivo.trim().toUpperCase()
                .replace("-", "_")
                .replace(" ", "_");
        return normalizado.contains("SEM_JUSTA_CAUSA")
                || normalizado.contains("SEM_JUSTA")
                || normalizado.equals("ACORDO_MUTUAL");
    }
}
