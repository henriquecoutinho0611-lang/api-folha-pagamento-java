package com.example.CalculosTrabalhistas;


import com.example.CalculosTrabalhistas.mapper.CaculosMapper;
import com.example.CalculosTrabalhistas.service.Service;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EmpregadoServicetest {


    @Test
    void DeveRetornarZeroQuandoSalarioNaoGeraIrrf(){

        Service empregado = new Service();


        BigDecimal resutado = empregado.faixaIRRF(new BigDecimal("5001.00"));


        assertEquals(0,   resutado.compareTo(BigDecimal.ZERO));





    }


}
