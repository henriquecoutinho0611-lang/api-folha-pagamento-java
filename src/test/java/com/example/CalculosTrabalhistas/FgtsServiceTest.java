package com.example.CalculosTrabalhistas;

import com.example.CalculosTrabalhistas.service.FgtsService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FgtsServiceTest {

    private final FgtsService service = new FgtsService();

    @Test
    void calculaMultaDeQuarentaPorCentoNaDemissaoSemJustaCausa() {
        FgtsService.ResumoFgtsRescisao resultado = service.calcularResumoRescisao(
                new BigDecimal("1000.00"),
                new BigDecimal("10000.00"),
                "SEM_JUSTA_CAUSA"
        );

        assertEquals(new BigDecimal("4032.00"), resultado.multa());
        assertEquals(new BigDecimal("14112.00"), resultado.total());
    }
}
