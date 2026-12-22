package com.example.templatespring.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.templatespring.entity.enums.TipoNotificacao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

@DataJpaTest
class InvestimentoConsultaRepositoryTest {

    @Autowired
    private InvestimentoRepository investimentoRepository;

    @Test
    void consultaAdministrativaAceitaFiltrosSemFalharComCatalogoVazio() {
        var pagina = investimentoRepository.buscarConsultaAdministrativa(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                TipoNotificacao.FALHA,
                PageRequest.of(0, 20));

        assertThat(pagina.getContent()).isEmpty();
        assertThat(pagina.getTotalElements()).isZero();
    }
}
