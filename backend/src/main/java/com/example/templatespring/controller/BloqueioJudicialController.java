package com.example.templatespring.controller;

import com.example.templatespring.dto.bloqueio.request.BloqueioJudicialRequest;
import com.example.templatespring.dto.bloqueio.response.BloqueioHistoricoResponse;
import com.example.templatespring.dto.bloqueio.response.BloqueioJudicialResponse;
import com.example.templatespring.service.BloqueioJudicialService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/investimentos/{investimentoId}/bloqueios")
public class BloqueioJudicialController {

    private final BloqueioJudicialService bloqueioService;

    public BloqueioJudicialController(BloqueioJudicialService bloqueioService) {
        this.bloqueioService = bloqueioService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('BLOQUEIO_JUDICIAL_CRIAR')")
    public ResponseEntity<BloqueioJudicialResponse> criar(
            @PathVariable UUID investimentoId,
            @Valid @RequestBody BloqueioJudicialRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bloqueioService.criar(investimentoId, request));
    }

    @PutMapping("/{bloqueioId}")
    @PreAuthorize("hasAuthority('BLOQUEIO_JUDICIAL_ATUALIZAR')")
    public ResponseEntity<BloqueioJudicialResponse> atualizar(
            @PathVariable UUID investimentoId,
            @PathVariable UUID bloqueioId,
            @Valid @RequestBody BloqueioJudicialRequest request) {
        return ResponseEntity.ok(bloqueioService.atualizar(investimentoId, bloqueioId, request));
    }

    @PatchMapping("/{bloqueioId}")
    @PreAuthorize("hasAuthority('BLOQUEIO_JUDICIAL_REMOVER')")
    public ResponseEntity<BloqueioJudicialResponse> desbloquear(
            @PathVariable UUID investimentoId,
            @PathVariable UUID bloqueioId) {
        return ResponseEntity.ok(bloqueioService.desbloquear(investimentoId, bloqueioId));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('BLOQUEIO_JUDICIAL_CRIAR', 'BLOQUEIO_JUDICIAL_ATUALIZAR', 'BLOQUEIO_JUDICIAL_REMOVER')")
    public ResponseEntity<List<BloqueioJudicialResponse>> listar(
            @PathVariable UUID investimentoId) {
        return ResponseEntity.ok(bloqueioService.listarPorInvestimento(investimentoId));
    }

    @GetMapping("/historico")
    @PreAuthorize("hasAnyAuthority('BLOQUEIO_JUDICIAL_CRIAR', 'BLOQUEIO_JUDICIAL_ATUALIZAR', 'BLOQUEIO_JUDICIAL_REMOVER')")
    public ResponseEntity<List<BloqueioHistoricoResponse>> listarHistorico(
            @PathVariable UUID investimentoId) {
        return ResponseEntity.ok(bloqueioService.listarHistorico(investimentoId));
    }
}
