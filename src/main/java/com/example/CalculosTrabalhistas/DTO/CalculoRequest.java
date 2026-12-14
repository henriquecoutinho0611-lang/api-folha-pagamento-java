package com.example.CalculosTrabalhistas.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CalculoRequest(
        BigDecimal salarioBruto,
        boolean descontarValeTransporte,
        int diasTrabalhados,
        int mesesTrabalhados,
        BigDecimal saldoFgts,
        String motivoDemissao,
        int numeroDeSolicitacao,
        int trabalhoNoPeriodo,
        boolean feriasVencidas,
        LocalDate dataAdmissao,
        LocalDate dataDesligamento
) {
}
