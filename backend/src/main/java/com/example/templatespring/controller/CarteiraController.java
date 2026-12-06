package com.example.templatespring.controller;

import com.example.templatespring.dto.carteira.response.CarteiraAlertasResponse;
import com.example.templatespring.dto.carteira.response.CarteiraDistribuicaoTipoResponse;
import com.example.templatespring.dto.carteira.response.CarteiraResumoResponse;
import com.example.templatespring.dto.carteira.response.EvolucaoMensalResponse;
import com.example.templatespring.service.CarteiraService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/carteira")
@PreAuthorize("hasAnyAuthority('ROLE_INVESTIDOR', 'ROLE_ADMIN')")
public class CarteiraController {

    private final CarteiraService carteiraService;

    public CarteiraController(CarteiraService carteiraService) {
        this.carteiraService = carteiraService;
    }

    @GetMapping
    public ResponseEntity<CarteiraResumoResponse> obterResumo() {
        return ResponseEntity.ok(carteiraService.obterResumo());
    }

    @GetMapping("/evolucao")
    public ResponseEntity<List<EvolucaoMensalResponse>> obterEvolucao() {
        return ResponseEntity.ok(carteiraService.obterEvolucao());
    }

    @GetMapping("/distribuicao")
    public ResponseEntity<List<CarteiraDistribuicaoTipoResponse>> obterDistribuicao() {
        return ResponseEntity.ok(carteiraService.obterDistribuicaoPorTipo());
    }

    @GetMapping("/alertas")
    public ResponseEntity<CarteiraAlertasResponse> obterAlertas() {
        return ResponseEntity.ok(carteiraService.obterAlertas());
    }
}
