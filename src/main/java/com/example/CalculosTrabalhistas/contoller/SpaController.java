package com.example.CalculosTrabalhistas.contoller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Encaminha as rotas do frontend React (SPA) para seus respectivos arquivos HTML estáticos,
 * evitando erro 404 ao atualizar a página e preservando os metadados de SEO por rota.
 */
@Controller
public class SpaController {

    @GetMapping("/calculadora-salario-liquido")
    public String salarioLiquido() {
        return "forward:/calculadora-salario-liquido/index.html";
    }

    @GetMapping("/calculadora-ferias")
    public String ferias() {
        return "forward:/calculadora-ferias/index.html";
    }

    @GetMapping("/calculadora-decimo-terceiro")
    public String decimoTerceiro() {
        return "forward:/calculadora-decimo-terceiro/index.html";
    }

    @GetMapping("/calculadora-rescisao-trabalhista")
    public String rescisao() {
        return "forward:/calculadora-rescisao-trabalhista/index.html";
    }

    @GetMapping("/calculadora-seguro-desemprego")
    public String seguroDesemprego() {
        return "forward:/calculadora-seguro-desemprego/index.html";
    }
}
