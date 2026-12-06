package com.example.CalculosTrabalhistas;


import com.example.CalculosTrabalhistas.service.IrrfService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class IrrfServiceTest {


    @Test
    void deveRetornarZeroQuandoSalarioNaoGeraIrrf() {
        IrrfService irrfService = new IrrfService();
        BigDecimal resultado = irrfService.calcularDescontoIrrf(new BigDecimal("5000.00"));
        assertEquals(0, resultado.compareTo(BigDecimal.ZERO));
    }


}
