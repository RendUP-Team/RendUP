package com.example.templatespring.controller;

import com.example.templatespring.dto.notificacao.response.NotificacaoResponse;
import com.example.templatespring.dto.notificacao.response.NotificacoesNaoLidasResponse;
import com.example.templatespring.service.NotificacaoService;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notificacoes")
@PreAuthorize("hasAnyAuthority('ROLE_INVESTIDOR', 'ROLE_ADMIN')")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping
    public ResponseEntity<Page<NotificacaoResponse>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(notificacaoService.listar(pagina(page, size)));
    }

    @GetMapping("/nao-lidas/count")
    public ResponseEntity<NotificacoesNaoLidasResponse> contarNaoLidas() {
        return ResponseEntity.ok(new NotificacoesNaoLidasResponse(notificacaoService.contarNaoLidas()));
    }

    @PatchMapping("/{id}/lida")
    public ResponseEntity<NotificacaoResponse> marcarComoLida(@PathVariable UUID id) {
        return ResponseEntity.ok(notificacaoService.marcarComoLida(id));
    }

    @PatchMapping("/lidas")
    public ResponseEntity<NotificacoesNaoLidasResponse> marcarTodasComoLidas() {
        notificacaoService.marcarTodasComoLidas();
        return ResponseEntity.ok(new NotificacoesNaoLidasResponse(0));
    }

    @PostMapping("/{id}/reenviar")
    public ResponseEntity<NotificacaoResponse> reenviar(@PathVariable UUID id) {
        return ResponseEntity.ok(notificacaoService.reenviar(id));
    }

    private Pageable pagina(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "criadaEm"));
    }
}
