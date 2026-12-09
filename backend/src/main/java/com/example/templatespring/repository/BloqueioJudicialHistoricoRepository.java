package com.example.templatespring.repository;

import com.example.templatespring.entity.BloqueioJudicialHistorico;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BloqueioJudicialHistoricoRepository extends JpaRepository<BloqueioJudicialHistorico, UUID> {

    List<BloqueioJudicialHistorico> findByBloqueioIdOrderByDataEventoDesc(UUID bloqueioId);

    List<BloqueioJudicialHistorico> findByBloqueioInvestimentoIdOrderByDataEventoDesc(UUID investimentoId);
}
