package com.example.CalculosTrabalhistas.contoller;

import com.example.CalculosTrabalhistas.DTO.CalculoRequest;
import com.example.CalculosTrabalhistas.DTO.CalculoResponse;
import com.example.CalculosTrabalhistas.service.DecimoTerceiroService;
import com.example.CalculosTrabalhistas.service.FeriasService;
import com.example.CalculosTrabalhistas.service.RecisaoService;
import com.example.CalculosTrabalhistas.service.SalarioLiquidoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST responsável pelos endpoints de cálculos trabalhistas.
 */
@RestController
@RequestMapping("/calculos")
public class CalculoController {

    private final SalarioLiquidoService salarioLiquidoService;
    private final FeriasService feriasService;
    private final DecimoTerceiroService decimoTerceiroService;
    private final RecisaoService recisaoService;

    public CalculoController(SalarioLiquidoService salarioLiquidoService, FeriasService feriasService,
                             DecimoTerceiroService decimoTerceiroService, RecisaoService recisaoService) {
        this.salarioLiquidoService = salarioLiquidoService;
        this.feriasService = feriasService;
        this.decimoTerceiroService = decimoTerceiroService;
        this.recisaoService = recisaoService;
    }

    /** Verifica se a API está ativa e respondendo. */
    @GetMapping("/status")
    public String verificarStatus() {
        return "API disponível";
    }

    /** Calcula o salário líquido mensal com descontos de INSS, IRRF e vale-transporte. */
    @PostMapping
    public ResponseEntity<CalculoResponse> calcularSalarioLiquido(@RequestBody CalculoRequest dadosCalculo) {
        return ResponseEntity.status(HttpStatus.OK).body(salarioLiquidoService.calcularSalarioLiquido(dadosCalculo));
    }

    /** Calcula o 13º salário proporcional aos meses trabalhados no ano. */
    @PostMapping("/decimoTerceiro")
    public ResponseEntity<CalculoResponse> calcularDecimoTerceiro(@RequestBody CalculoRequest dadosCalculo) {
        return ResponseEntity.status(HttpStatus.OK).body(decimoTerceiroService.calcularDecimoTerceiro(dadosCalculo));
    }

    /** Calcula o valor das férias com o adicional constitucional de 1/3. */
    @PostMapping("/ferias")
    public ResponseEntity<CalculoResponse> calcularFerias(@RequestBody CalculoRequest dadosCalculo) {
        return ResponseEntity.status(HttpStatus.OK).body(feriasService.calcularFerias(dadosCalculo));
    }

    /** Calcula as verbas rescisórias, descontos e FGTS da rescisão contratual. */
    @PostMapping("/rescisao")
    public ResponseEntity<CalculoResponse> calcularRecisao(@RequestBody CalculoRequest dadosCalculo) {
        return ResponseEntity.status(HttpStatus.OK).body(recisaoService.calcularRecisao(dadosCalculo));
    }
}