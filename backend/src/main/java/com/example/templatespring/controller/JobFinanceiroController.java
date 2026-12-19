package com.example.templatespring.controller;

import com.example.templatespring.dto.job.response.JobExecucaoResponse;
import com.example.templatespring.entity.enums.TipoJobFinanceiro;
import com.example.templatespring.service.JobFinanceiroService;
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
@RequestMapping("/api/v1/jobs")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'JOB_FINANCEIRO_EXECUTAR')")
public class JobFinanceiroController {

    private final JobFinanceiroService jobFinanceiroService;

    public JobFinanceiroController(JobFinanceiroService jobFinanceiroService) {
        this.jobFinanceiroService = jobFinanceiroService;
    }

    @PostMapping("/{tipo}")
    public ResponseEntity<JobExecucaoResponse> executar(@PathVariable TipoJobFinanceiro tipo) {
        return ResponseEntity.ok(jobFinanceiroService.executar(tipo));
    }

    @PostMapping("/{id}/reprocessar")
    public ResponseEntity<JobExecucaoResponse> reprocessar(@PathVariable UUID id) {
        return ResponseEntity.ok(jobFinanceiroService.reprocessar(id));
    }

    @GetMapping
    public ResponseEntity<Page<JobExecucaoResponse>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(jobFinanceiroService.listar(pagina(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobExecucaoResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(jobFinanceiroService.buscar(id));
    }

    private Pageable pagina(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "iniciadoEm"));
    }
}
