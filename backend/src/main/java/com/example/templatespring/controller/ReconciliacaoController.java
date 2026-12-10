package com.example.templatespring.controller;

import com.example.templatespring.dto.reconciliacao.response.ReconciliacaoResponse;
import com.example.templatespring.service.ReconciliacaoService;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reconciliacoes")
@PreAuthorize("hasAuthority('RECONCILIACAO_EXECUTAR')")
public class ReconciliacaoController {

    private final ReconciliacaoService reconciliacaoService;

    public ReconciliacaoController(ReconciliacaoService reconciliacaoService) {
        this.reconciliacaoService = reconciliacaoService;
    }

    @PostMapping
    public ResponseEntity<ReconciliacaoResponse> executar() {
        return ResponseEntity.ok(reconciliacaoService.executar());
    }

    @GetMapping
    public ResponseEntity<Page<ReconciliacaoResponse>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reconciliacaoService.listar(pagina(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReconciliacaoResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(reconciliacaoService.buscar(id));
    }

    private Pageable pagina(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "executadaEm"));
    }
}
