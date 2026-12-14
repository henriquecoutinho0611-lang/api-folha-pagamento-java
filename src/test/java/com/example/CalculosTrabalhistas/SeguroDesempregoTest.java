package com.example.CalculosTrabalhistas;
import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import com.example.CalculosTrabalhistas.DTO.SeguroDesempregoDTO;
import com.example.CalculosTrabalhistas.service.CalculoService;
import com.example.CalculosTrabalhistas.service.SeguroDesemprego;
import com.example.CalculosTrabalhistas.service.ValidadorRescisaoService;
import com.example.CalculosTrabalhistas.service.VerbasRescisoriasService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeguroDesempregoTest {

    private final CalculoService calculoService = new CalculoService();
    private final SeguroDesemprego service = new SeguroDesemprego(
            calculoService,
            new ValidadorRescisaoService(),
            new VerbasRescisoriasService(calculoService)
    );

    @Test
    void calculaPrimeiraSolicitacaoFaixa1EQuatroParcelas() {
        CalculoRequest dados = new CalculoRequest(
                new BigDecimal("2000.00"), false, 30, 18,
                BigDecimal.ZERO, "SEM_JUSTA_CAUSA", 1, 18, false,
                LocalDate.of(2024, 1, 1), LocalDate.of(2025, 6, 30)
        );

        SeguroDesempregoDTO resultado = service.seguroDesemprego(dados);

        assertTrue(resultado.elegivel());
        assertEquals(new BigDecimal("1621.00"), resultado.valor());
        assertEquals(4, resultado.quantidade());
    }

    @Test
    void calculaSegundaSolicitacaoFaixa2ECincoParcelas() {
        CalculoRequest dados = new CalculoRequest(
                new BigDecimal("2000"), false, 30, 24,
                BigDecimal.ZERO, "SEM_JUSTA_CAUSA", 2, 12, false,
                LocalDate.of(2024, 1, 1), LocalDate.of(2025, 12, 31)
        );

        SeguroDesempregoDTO resultado = service.seguroDesemprego(dados);

        assertTrue(resultado.elegivel());
        assertEquals(new BigDecimal("1621.00"), resultado.valor());
        assertEquals(5, resultado.quantidade());
    }

    @Test
    void calculaTerceiraSolicitacaoETetoSalarialETresParcelas() {
        CalculoRequest dados = new CalculoRequest(
                new BigDecimal("5000.00"), false, 30, 6,
                BigDecimal.ZERO, "SEM_JUSTA_CAUSA", 3, 6, false,
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 6, 30)
        );

        SeguroDesempregoDTO resultado = service.seguroDesemprego(dados);

        assertTrue(resultado.elegivel());
        assertEquals(new BigDecimal("2518.65"), resultado.valor());
        assertEquals(3, resultado.quantidade());
    }

    @Test
    void naoPermitePrimeiraSolicitacaoComMenosDeDozeMeses() {
        CalculoRequest dados = new CalculoRequest(
                new BigDecimal("2500.00"), false, 30, 11,
                BigDecimal.ZERO, "SEM_JUSTA_CAUSA", 1, 11, false,
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 11, 30)
        );

        SeguroDesempregoDTO resultado = service.seguroDesemprego(dados);

        assertFalse(resultado.elegivel());
        assertEquals(0, resultado.quantidade());
        assertNull(resultado.valor());
    }

    @Test
    void naoPermitePrimeiraSolicitacaoComNoveMeses() {
        CalculoRequest dados = new CalculoRequest(
                new BigDecimal("2500.00"), false, 30, 9,
                BigDecimal.ZERO, "SEM_JUSTA_CAUSA", 1, 9, false,
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 9, 30)
        );

        SeguroDesempregoDTO resultado = service.seguroDesemprego(dados);

        assertFalse(resultado.elegivel());
        assertEquals(0, resultado.quantidade());
    }

    @Test
    void naoPermiteSeguroDesempregoEmPedidoDeDemissao() {
        CalculoRequest dados = new CalculoRequest(
                new BigDecimal("2500.00"), false, 30, 24,
                BigDecimal.ZERO, "PEDIDO_DEMISSAO", 1, 24, false,
                LocalDate.of(2024, 1, 1), LocalDate.of(2025, 12, 31)
        );

        SeguroDesempregoDTO resultado = service.seguroDesemprego(dados);

        assertFalse(resultado.elegivel());
        assertEquals(0, resultado.quantidade());
    }
}