package com.example.templatespring.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.templatespring.dto.job.response.JobExecucaoResponse;
import com.example.templatespring.entity.Investimento;
import com.example.templatespring.entity.JobExecucao;
import com.example.templatespring.entity.enums.StatusInvestimento;
import com.example.templatespring.entity.enums.TipoJobFinanceiro;
import com.example.templatespring.entity.security.Usuario;
import com.example.templatespring.repository.InvestimentoRepository;
import com.example.templatespring.repository.JobExecucaoRepository;
import com.example.templatespring.repository.UsuarioRepository;
import com.example.templatespring.service.catalogo.CatalogoSincronizacaoService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JobFinanceiroServiceTest {

    @Mock
    private UsuarioAutenticadoService usuarioAutenticadoService;

    @Mock
    private JobExecucaoRepository jobRepository;

    @Mock
    private InvestimentoRepository investimentoRepository;

    @Mock
    private NotificacaoService notificacaoService;

    @Mock
    private CatalogoSincronizacaoService catalogoSincronizacaoService;

    @Mock
    private UsuarioRepository usuarioRepository;

    private JobFinanceiroService service;
    private Usuario usuario;
    private Investimento investimento;

    @BeforeEach
    void setUp() {
        service = new JobFinanceiroService(
                usuarioAutenticadoService,
                jobRepository,
                investimentoRepository,
                notificacaoService,
                catalogoSincronizacaoService,
                usuarioRepository);

        usuario = new Usuario();
        usuario.setId(UUID.randomUUID());
        usuario.setNome("Administrador");

        investimento = new Investimento();
        investimento.setId(UUID.randomUUID());
        investimento.setUsuario(usuario);
        investimento.setValorAplicado(new BigDecimal("100.00"));
        investimento.setValorAtual(new BigDecimal("100.00"));
        investimento.setTaxaContratada(new BigDecimal("0.10"));
        investimento.setDataAplicacao(LocalDate.now().minusDays(30));
        investimento.setStatus(StatusInvestimento.ATIVO);
        investimento.setUpdatedAt(LocalDateTime.now().minusDays(1));

        when(usuarioAutenticadoService.get()).thenReturn(usuario);
        when(jobRepository.save(any(JobExecucao.class))).thenAnswer(invocation -> {
            JobExecucao execucao = invocation.getArgument(0);
            if (execucao.getId() == null) {
                execucao.setId(UUID.randomUUID());
            }
            return execucao;
        });
    }

    @Test
    void executaValorizacaoSemDuplicarQuandoJobEhRepetido() {
        when(investimentoRepository.findByStatus(StatusInvestimento.ATIVO))
                .thenReturn(List.of(investimento));

        JobExecucaoResponse primeira = service.executar(TipoJobFinanceiro.VALORIZACAO);
        BigDecimal valorDepoisDaPrimeira = investimento.getValorAtual();
        JobExecucaoResponse segunda = service.executar(TipoJobFinanceiro.VALORIZACAO);

        assertEquals("CONCLUIDO", primeira.getStatus().name());
        assertEquals(1, primeira.getItensProcessados());
        assertEquals("CONCLUIDO", segunda.getStatus().name());
        assertEquals(valorDepoisDaPrimeira, investimento.getValorAtual());
        verify(investimentoRepository).save(investimento);
    }

    @Test
    void registraFalhaEPermiteReprocessamentoEmNovaExecucao() {
        when(investimentoRepository.findByStatus(StatusInvestimento.ATIVO))
                .thenReturn(List.of(investimento));
        doThrow(new RuntimeException("provedor indisponível"))
                .doNothing()
                .when(notificacaoService)
                .notificarValorizacao(any(), any(), any());

        JobExecucaoResponse falha = service.executar(TipoJobFinanceiro.VALORIZACAO);

        assertEquals("FALHA", falha.getStatus().name());
        assertEquals(1, falha.getItensComFalha());
        assertNotNull(falha.getFalhas());

        when(jobRepository.findById(falha.getId()))
                .thenReturn(Optional.of(jobFromResponse(falha)));
        JobExecucaoResponse reprocessada = service.reprocessar(falha.getId());

        assertEquals("CONCLUIDO", reprocessada.getStatus().name());
        assertEquals(falha.getId(), reprocessada.getReprocessamentoDeId());
        assertTrue(reprocessada.getItensComFalha() == 0);
    }

    private JobExecucao jobFromResponse(JobExecucaoResponse response) {
        JobExecucao job = new JobExecucao();
        job.setId(response.getId());
        job.setTipo(response.getTipo());
        job.setStatus(response.getStatus());
        job.setIniciadoEm(response.getIniciadoEm());
        job.setFinalizadoEm(response.getFinalizadoEm());
        job.setItensProcessados(response.getItensProcessados());
        job.setItensComFalha(response.getItensComFalha());
        job.setFalhas(response.getFalhas());
        job.setMensagem(response.getMensagem());
        job.setUsuarioExecutor(usuario);
        return job;
    }
}
