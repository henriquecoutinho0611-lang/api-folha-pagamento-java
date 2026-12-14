package com.example.CalculosTrabalhistas.DTO;

import java.math.BigDecimal;

public record SeguroDesempregoDTO(
        boolean elegivel,
        BigDecimal valor,
        int quantidade,
        String mensagem
){

};
