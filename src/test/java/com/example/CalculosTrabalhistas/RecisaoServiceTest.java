package com.example.CalculosTrabalhistas;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import com.example.CalculosTrabalhistas.DTO.CalculoResponse;
import com.example.CalculosTrabalhistas.service.CalculoService;
import com.example.CalculosTrabalhistas.service.FgtsService;
import com.example.CalculosTrabalhistas.service.InssService;
import com.example.CalculosTrabalhistas.service.IrrfService;
import com.example.CalculosTrabalhistas.service.RecisaoService;
import com.example.CalculosTrabalhistas.service.ValidadorRescisaoService;
import com.example.CalculosTrabalhistas.service.VerbasRescisoriasService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.springframework.web.server.ResponseStatusException;

class RecisaoServiceTest {
    private final CalculoService calculoService = new CalculoService();
    private final RecisaoService service = new RecisaoService(
            new ValidadorRescisaoService(),
            new VerbasRescisoriasService(calculoService),
            new InssService(),
            new IrrfService(),
            calculoService,
            new FgtsService());

    @Test
    void calculaVerbasDaRescisaoEMultaFgts() {
        CalculoRequest dados = new CalculoRequest(
                new BigDecimal("3000.00"), false, 15, 6,
                new BigDecimal("5000.00"), "SEM_JUSTA_CAUSA", true,
                LocalDate.of(2024, 7, 1), LocalDate.of(2025, 12, 31));

        CalculoResponse resultado = service.calcularRecisao(dados);

        assertEquals(new BigDecimal("14999.85"), resultado.salarioBruto());
        assertEquals(new BigDecimal("3000.00"), resultado.saldoSalario());
        assertEquals(new BigDecimal("3000.00"), resultado.decimoTerceiro());
        assertEquals(new BigDecimal("3999.90"), resultado.acrescimoFerias());
        assertEquals(new BigDecimal("1999.95"), resultado.feriasPopocional());
        assertEquals(new BigDecimal("3000.00"), resultado.avisoIndenizado());
        assertEquals(new BigDecimal("720.00"), resultado.depositoFgts());
        assertEquals(new BigDecimal("2288.00"), resultado.multaFgts());
        assertEquals(new BigDecimal("8008.00"), resultado.totalFgtsRescisao());
    }

    @Test
    void calculaMultaDeVintePorCentoNoAcordo() {
        CalculoRequest dados = new CalculoRequest(
                new BigDecimal("3000.00"), false, 15, 6,
                new BigDecimal("5000.00"), "ACORDO_MUTUAL", false,
                LocalDate.of(2025, 7, 1), LocalDate.of(2025, 12, 31));

        CalculoResponse resultado = service.calcularRecisao(dados);

        assertEquals(new BigDecimal("9499.95"), resultado.salarioBruto());
        assertEquals(new BigDecimal("1120.00"), resultado.multaFgts());
        assertEquals(new BigDecimal("6720.00"), resultado.totalFgtsRescisao());
    }

    @Test
    void naoAplicaMultaFgtsEmPedidoDeDemissao() {
        CalculoRequest dados = new CalculoRequest(
                new BigDecimal("3000.00"), false, 15, 6,
                new BigDecimal("5000.00"), "PEDIDO_DEMISSAO", false,
                LocalDate.of(2025, 7, 1), LocalDate.of(2025, 12, 31));

        CalculoResponse resultado = service.calcularRecisao(dados);

        assertEquals(new BigDecimal("0.00"), resultado.multaFgts());
        assertEquals(resultado.saldoFgts().add(resultado.depositoFgts()), resultado.totalFgtsRescisao());
    }

    @Test
    void calculaDecimoNoAnoDoDesligamentoEFeriasDesdeUltimoAniversario() {
        CalculoRequest dados = new CalculoRequest(
                new BigDecimal("3000.00"), false, 20, 12,
                BigDecimal.ZERO, "SEM_JUSTA_CAUSA", false,
                LocalDate.of(2025, 7, 20), LocalDate.of(2026, 8, 20));

        CalculoResponse resultado = service.calcularRecisao(dados);

        assertEquals(new BigDecimal("2000.00"), resultado.decimoTerceiro());
        assertEquals(new BigDecimal("333.32"), resultado.feriasPopocional());
        assertEquals(new BigDecimal("2000.00"), resultado.saldoSalario());
    }

    @Test
    void considera15DiasTrabalhadosNoMesEIgnora14Dias() {
        CalculoRequest quinzeDias = new CalculoRequest(
                new BigDecimal("3000.00"), false, 15, 12,
                BigDecimal.ZERO, "PEDIDO_DEMISSAO", false,
                LocalDate.of(2026, 7, 17), LocalDate.of(2026, 7, 31));
        CalculoRequest quatorzeDias = new CalculoRequest(
                new BigDecimal("3000.00"), false, 14, 12,
                BigDecimal.ZERO, "PEDIDO_DEMISSAO", false,
                LocalDate.of(2026, 7, 18), LocalDate.of(2026, 7, 31));

        CalculoResponse resultadoQuinzeDias = service.calcularRecisao(quinzeDias);
        CalculoResponse resultadoQuatorzeDias = service.calcularRecisao(quatorzeDias);

        assertEquals(new BigDecimal("250.00"), resultadoQuinzeDias.decimoTerceiro());
        assertEquals(new BigDecimal("333.32"), resultadoQuinzeDias.feriasPopocional());
        assertEquals(new BigDecimal("0.00"), resultadoQuatorzeDias.decimoTerceiro());
        assertEquals(new BigDecimal("0.00"), resultadoQuatorzeDias.feriasPopocional());
    }

    @Test
    void naoPermiteFeriasVencidasAntesDeCompletarUmAno() {
        CalculoRequest dados = new CalculoRequest(
                new BigDecimal("3000.00"), false, 20, 1,
                BigDecimal.ZERO, "PEDIDO_DEMISSAO", true,
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 8, 31));

        assertThrows(ResponseStatusException.class, () -> service.calcularRecisao(dados));
    }

    @Test
    void truncaFracaoDeCentavoAoCalcularFerias() {
        CalculoRequest dados = new CalculoRequest(
                new BigDecimal("1000.01"), false, 30, 1,
                BigDecimal.ZERO, "PEDIDO_DEMISSAO", true,
                LocalDate.of(2025, 1, 1), LocalDate.of(2026, 1, 1));

        CalculoResponse resultado = service.calcularRecisao(dados);

        assertEquals(new BigDecimal("1333.31"), resultado.acrescimoFerias());
        assertEquals(new BigDecimal("0.00"), resultado.feriasPopocional());
    }
}
