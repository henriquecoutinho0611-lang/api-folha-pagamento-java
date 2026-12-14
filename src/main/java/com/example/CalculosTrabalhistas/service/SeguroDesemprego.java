package com.example.CalculosTrabalhistas.service;


import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import com.example.CalculosTrabalhistas.DTO.SeguroDesempregoDTO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class SeguroDesemprego {
    private final CalculoService service;
    private final ValidadorRescisaoService validador;
    private final VerbasRescisoriasService verbas;

    public SeguroDesemprego(CalculoService service, ValidadorRescisaoService validador, VerbasRescisoriasService verbas) {
        this.service = service;
        this.validador = validador;
        this.verbas = verbas;
    }


    public SeguroDesempregoDTO seguroDesemprego(CalculoRequest dados) {
        validador.validar(dados);

        boolean elegivelPorTempo = numeroDeSolicitacaoElegivel(dados);
        boolean demissaoElegivel = "SEM_JUSTA_CAUSA".equalsIgnoreCase(dados.motivoDemissao());

        if (!elegivelPorTempo || !demissaoElegivel) {
            return new SeguroDesempregoDTO(
                    false,
                    null,
                    0,
                    "Com base nas informações, não há direito ao seguro-desemprego."
            );
        }

        var piso = new BigDecimal("1621");
        var valorDaParcela = piso.max(calcularValor(dados));
        var quantidadeDeParcelas = calcularParcelas(dados);

        return new SeguroDesempregoDTO(
                true,
                service.arredondarMoeda(valorDaParcela),
                quantidadeDeParcelas,
                null
        );
    }

    private boolean numeroDeSolicitacaoElegivel(CalculoRequest dados) {
        int periodoTrabalhado = trabalhoNoPeriodo(dados);
        return switch (dados.numeroDeSolicitacao()) {
            case 1 -> periodoTrabalhado >= 12;
            case 2 -> periodoTrabalhado >= 9;
            default -> dados.numeroDeSolicitacao() >= 3 && periodoTrabalhado >= 6;
        };
    }

    private BigDecimal calcularValor(CalculoRequest dados) {
        BigDecimal salario = dados.salarioBruto();

        if (salario.compareTo(new BigDecimal("2222.17")) <= 0) {
            return salario.multiply(new BigDecimal("0.80"));
        }

        if (salario.compareTo(new BigDecimal("3703.99")) <= 0) {
            return salario.subtract(new BigDecimal("2222.17")).
                    multiply(new BigDecimal("0.50")).add(new BigDecimal("1777.74"));
        } else {

            return new BigDecimal("2518.65");
        }


    }

    private int trabalhoNoPeriodo(CalculoRequest dados) {
        int periodoInformado = dados.trabalhoNoPeriodo();
        int meses = verbas.contarMesesComMinimoDe15Dias(dados.dataAdmissao(), dados.dataDesligamento());
        return Math.max(periodoInformado, meses);
    }

    private int calcularParcelas(CalculoRequest dados) {
        int mesesTrabalhados = trabalhoNoPeriodo(dados);
        if (mesesTrabalhados < 12) {
            return 3;
        }
        if (mesesTrabalhados < 24) {
            return 4;
        }
        return 5;
    }
}
