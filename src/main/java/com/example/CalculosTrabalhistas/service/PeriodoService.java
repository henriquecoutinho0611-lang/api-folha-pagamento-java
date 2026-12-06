package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.Periodo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PeriodoService {

    public long calculaPeriodo(Periodo periodo) {

        LocalDate dataEntrada = periodo.dataEntrada().atEndOfMonth();
        LocalDate dataSaida = periodo.dataSaida().atEndOfMonth();

        return ChronoUnit.MONTHS.between(dataEntrada.withDayOfMonth(1), dataSaida.withDayOfMonth(1));


    }
}
