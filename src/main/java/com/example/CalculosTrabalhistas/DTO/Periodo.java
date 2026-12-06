package com.example.CalculosTrabalhistas.DTO;

import java.time.YearMonth;

public record Periodo(YearMonth dataEntrada, YearMonth dataSaida, boolean cacularesisao) {
}
