package com.example.CalculosTrabalhistas.DTO;

import java.math.BigDecimal;

public record CalculoResponse(
        BigDecimal salarioBruto,
        BigDecimal salarioLiquido,
        BigDecimal descontoInss,
        BigDecimal descontoValeTransporte,
        BigDecimal descontoIrrf,
        BigDecimal descontoPensao,
        BigDecimal descontoTotal,
        BigDecimal acrescimoFerias,
        BigDecimal avisoIndenizado,
        BigDecimal feriasPopocional,
        BigDecimal saldoSalario,
        BigDecimal decimoTerceiro,
        BigDecimal depositoFgts,
        BigDecimal saldoFgts,
        BigDecimal multaFgts,
        BigDecimal totalFgtsRescisao) {
}
