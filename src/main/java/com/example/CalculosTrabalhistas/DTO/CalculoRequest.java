package com.example.CalculosTrabalhistas.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CalculoRequest(
        BigDecimal salarioBruto,
        boolean descontarValeTransporte,
        int diasTrabalhados,
        int mesesTrabalhados,
        int anosTrabalhados,
        BigDecimal saldoFgts,
        String motivoDenisao,
        boolean feriasVencidas,
        LocalDate dataAdmissao,
        LocalDate dataDesligamento

) {
}
