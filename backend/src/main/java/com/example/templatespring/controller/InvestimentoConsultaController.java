package com.example.templatespring.controller;

import com.example.templatespring.dto.investimento.response.InvestimentoConsultaDetalheResponse;
import com.example.templatespring.dto.investimento.response.InvestimentoConsultaResponse;
import com.example.templatespring.dto.movimentacao.response.MovimentacaoSaldoResponse;
import com.example.templatespring.entity.enums.StatusInvestimento;
import com.example.templatespring.entity.enums.TipoProduto;
import com.example.templatespring.service.InvestimentoConsultaService;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/investimentos")
public class InvestimentoConsultaController {

    private final InvestimentoConsultaService investimentoConsultaService;

    public InvestimentoConsultaController(InvestimentoConsultaService investimentoConsultaService) {
        this.investimentoConsultaService = investimentoConsultaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_INVESTIDOR', 'ROLE_ADMIN')")
    public ResponseEntity<Page<InvestimentoConsultaResponse>> listar(
            @RequestParam(required = false) StatusInvestimento status,
            @RequestParam(required = false) TipoProduto tipoProduto,
            @RequestParam(required = false) String nomeProduto,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size) {
        return ResponseEntity.ok(investimentoConsultaService.listarDoUsuario(
                status, tipoProduto, nomeProduto, pagina(page, size, "createdAt")));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_INVESTIDOR', 'ROLE_ADMIN')")
    public ResponseEntity<InvestimentoConsultaDetalheResponse> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(investimentoConsultaService.buscarDoUsuario(id));
    }

    @GetMapping("/{id}/movimentacoes")
    @PreAuthorize("hasAnyAuthority('ROLE_INVESTIDOR', 'ROLE_ADMIN')")
    public ResponseEntity<Page<MovimentacaoSaldoResponse>> listarMovimentacoes(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(investimentoConsultaService.listarMovimentacoesDoUsuario(
                id, pagina(page, size, "dataMovimentacao")));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'INVESTIMENTO_VISUALIZAR_TODOS')")
    public ResponseEntity<Page<InvestimentoConsultaResponse>> listarAdministrativamente(
            @RequestParam(required = false) StatusInvestimento status,
            @RequestParam(required = false) TipoProduto tipoProduto,
            @RequestParam(required = false) String nomeProduto,
            @RequestParam(required = false) String usuario,
            @RequestParam(required = false) LocalDate vencimentoAte,
            @RequestParam(required = false) Boolean bloqueado,
            @RequestParam(required = false) Boolean falha,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(investimentoConsultaService.listarAdministrativamente(
                status,
                tipoProduto,
                nomeProduto,
                usuario,
                vencimentoAte,
                bloqueado,
                falha,
                pagina(page, size, "createdAt")));
    }

    private Pageable pagina(int page, int size, String campoOrdenacao) {
        int pagina = Math.max(page, 0);
        int tamanho = Math.min(Math.max(size, 1), 50);
        return PageRequest.of(pagina, tamanho, Sort.by(Sort.Direction.DESC, campoOrdenacao));
    }
}
