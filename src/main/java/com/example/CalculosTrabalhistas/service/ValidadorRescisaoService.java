package com.example.CalculosTrabalhistas.service;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

/**
 * Serviço responsável por validar os dados de entrada do cálculo de rescisão.
 */
@Service
public class ValidadorRescisaoService {

    /**
     * Valida salário, saldo de FGTS, datas contratuais e elegibilidade de férias vencidas.
     */
    public void validar(CalculoRequest dados) {
        if (dados == null || dados.salarioBruto() == null
                || dados.salarioBruto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe um salario bruto valido.");
        }
        if (dados.saldoFgts() != null && dados.saldoFgts().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O saldo do FGTS não pode ser negativo.");
        }
        if (dados.dataAdmissao() == null || dados.dataDesligamento() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe as datas de admissão e desligamento.");
        }
        if (dados.dataDesligamento().isBefore(dados.dataAdmissao())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A data de desligamento não pode ser anterior à data de admissão.");
        }
        if (dados.feriasVencidas()
                && dados.dataDesligamento().isBefore(dados.dataAdmissao().plusYears(1))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Férias vencidas só podem ser informadas após completar 12 meses de contrato.");
        }
    }
}
