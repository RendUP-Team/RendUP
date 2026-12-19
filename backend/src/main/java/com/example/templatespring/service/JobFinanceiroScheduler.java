package com.example.templatespring.service;

import com.example.templatespring.dto.job.response.JobExecucaoResponse;
import com.example.templatespring.entity.enums.TipoJobFinanceiro;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class JobFinanceiroScheduler {

    private final JobFinanceiroService jobFinanceiroService;

    @Scheduled(
            cron = "${jobs.financeiros.valorizacao-cron:0 0 2 * * *}",
            zone = "${jobs.financeiros.time-zone:America/Sao_Paulo}")
    public void executarValorizacaoDiaria() {
        try {
            JobExecucaoResponse resultado = jobFinanceiroService
                    .executarAgendado(TipoJobFinanceiro.VALORIZACAO);
            log.info(
                    "Job automático de valorização concluído: id={}, status={}, processados={}, falhas={}",
                    resultado.getId(),
                    resultado.getStatus(),
                    resultado.getItensProcessados(),
                    resultado.getItensComFalha());
        } catch (RuntimeException exception) {
            log.error("Falha ao iniciar o job automático de valorização diária.", exception);
        }
    }
}
