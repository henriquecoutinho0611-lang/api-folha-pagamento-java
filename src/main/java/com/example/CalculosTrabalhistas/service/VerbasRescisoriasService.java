package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

/**
 * Serviço responsável pelo cálculo das verbas rescisórias (proventos)
 * e pela contagem de avos conforme as regras da CLT.
 */
@Service
public class VerbasRescisoriasService {

    private static final int DIAS_MES_COMERCIAL = 30;
    private static final int MINIMO_DIAS_PARA_AVO = 15;

    private final CalculoService calculoService;

    public VerbasRescisoriasService(CalculoService calculoService) {
        this.calculoService = calculoService;
    }

    /** Agrupa todos os proventos apurados na rescisão. */
    public record VerbasRescisorias(
            BigDecimal saldoSalario,
            BigDecimal decimoTerceiro,
            BigDecimal feriasVencidas,
            BigDecimal feriasProporcionais,
            BigDecimal avisoIndenizado,
            BigDecimal totalBruto
    ) {}

    /** Calcula todas as verbas rescisórias devidas ao colaborador. */
    public VerbasRescisorias calcular(CalculoRequest dados) {
        BigDecimal salario = dados.salarioBruto();

        BigDecimal saldoSalario = calcularSaldoSalario(salario, dados.dataDesligamento());
        BigDecimal decimoTerceiro = calcularDecimoTerceiroProporcional(
                salario, dados.dataAdmissao(), dados.dataDesligamento());
        BigDecimal feriasVencidas = calcularFeriasVencidas(
                salario, dados.feriasVencidas(), dados.dataAdmissao(), dados.dataDesligamento());
        int mesesFerias = contarMesesFeriasProporcionais(dados.dataAdmissao(), dados.dataDesligamento());
        BigDecimal feriasProporcionais = calculoService.calcularFeriasProporcionais(salario, mesesFerias);
        BigDecimal avisoIndenizado = incluiAvisoIndenizado(dados.motivoDenisao())
                ? salario
                : BigDecimal.ZERO;

        BigDecimal totalBruto = saldoSalario
                .add(decimoTerceiro)
                .add(feriasVencidas)
                .add(avisoIndenizado)
                .add(feriasProporcionais);

        return new VerbasRescisorias(
                saldoSalario,
                decimoTerceiro,
                feriasVencidas,
                feriasProporcionais,
                avisoIndenizado,
                totalBruto
        );
    }

    private BigDecimal calcularSaldoSalario(BigDecimal salario, LocalDate dataDesligamento) {
        // Meses de 31 dias são limitados a 30 dias pelo critério comercial.
        BigDecimal diasTrabalhadosNoMes = BigDecimal.valueOf(
                Math.min(dataDesligamento.getDayOfMonth(), DIAS_MES_COMERCIAL));
        return salario.multiply(diasTrabalhadosNoMes)
                .divide(BigDecimal.valueOf(DIAS_MES_COMERCIAL), 2, RoundingMode.DOWN);
    }

    private BigDecimal calcularDecimoTerceiroProporcional(
            BigDecimal salario, LocalDate dataAdmissao, LocalDate dataDesligamento) {
        LocalDate inicioAnoDesligamento = LocalDate.of(dataDesligamento.getYear(), 1, 1);
        LocalDate inicioVinculoNoAno = dataAdmissao.isAfter(inicioAnoDesligamento)
                ? dataAdmissao
                : inicioAnoDesligamento;
        int mesesDecimoTerceiro = contarMesesComMinimoDe15Dias(inicioVinculoNoAno, dataDesligamento);

        return salario.multiply(BigDecimal.valueOf(mesesDecimoTerceiro))
                .divide(BigDecimal.valueOf(12), 2, RoundingMode.DOWN);
    }

    private BigDecimal calcularFeriasVencidas(
            BigDecimal salario, boolean possuiFeriasVencidas, LocalDate dataAdmissao, LocalDate dataDesligamento) {
        boolean periodoAquisitivoCompleto = !dataDesligamento.isBefore(dataAdmissao.plusYears(1));
        if (possuiFeriasVencidas && periodoAquisitivoCompleto) {
            return calculoService.calcularFeriasComAdicional(salario);
        }
        return BigDecimal.ZERO;
    }

    // Regra da CLT: cada mês do ano civil com pelo menos 15 dias trabalhados gera 1/12 de 13º.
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

            if (diasNoMes >= MINIMO_DIAS_PARA_AVO) {
                meses++;
            }
            mesAtual = mesAtual.plusMonths(1);
        }
        return meses;
    }

    // Férias proporcionais são contadas a partir do último aniversário do contrato.
    private int contarMesesFeriasProporcionais(LocalDate dataAdmissao, LocalDate dataDesligamento) {
        long anosCompletos = ChronoUnit.YEARS.between(dataAdmissao, dataDesligamento);
        LocalDate inicioPeriodoAquisitivo = dataAdmissao.plusYears(anosCompletos);
        long mesesCompletos = ChronoUnit.MONTHS.between(inicioPeriodoAquisitivo, dataDesligamento);
        LocalDate inicioFracao = inicioPeriodoAquisitivo.plusMonths(mesesCompletos);
        long diasFracao = ChronoUnit.DAYS.between(inicioFracao, dataDesligamento) + 1;

        if (diasFracao >= MINIMO_DIAS_PARA_AVO) {
            mesesCompletos++;
        }
        return Math.toIntExact(mesesCompletos);
    }

    private boolean incluiAvisoIndenizado(String motivo) {
        if (motivo == null) {
            return false;
        }

        String normalizado = motivo.trim()
                .toUpperCase()
                .replace("-", "_")
                .replace(" ", "_");
        return normalizado.contains("SEM_JUSTA_CAUSA")
                || normalizado.contains("SEM_JUSTA")
                || normalizado.equals("ACORDO_MUTUAL");
    }
}
