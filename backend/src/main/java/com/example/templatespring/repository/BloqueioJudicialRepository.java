package com.example.templatespring.repository;

import com.example.templatespring.entity.BloqueioJudicial;
import com.example.templatespring.entity.enums.StatusBloqueio;
import com.example.templatespring.entity.enums.StatusInvestimento;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BloqueioJudicialRepository extends JpaRepository<BloqueioJudicial, UUID> {

    List<BloqueioJudicial> findByInvestimentoIdOrderByDataBloqueioDesc(UUID investimentoId);

    Optional<BloqueioJudicial> findByIdAndInvestimentoId(UUID id, UUID investimentoId);

    boolean existsByInvestimentoIdAndStatus(UUID investimentoId, StatusBloqueio status);

    @Query("""
            select coalesce(sum(b.valorBloqueado), 0)
            from BloqueioJudicial b
            where b.investimento.id = :investimentoId
              and b.status = :status
            """)
    BigDecimal somarAtivos(
            @Param("investimentoId") UUID investimentoId,
            @Param("status") StatusBloqueio status);

    @Query("""
            select coalesce(sum(b.valorBloqueado), 0)
            from BloqueioJudicial b
            where b.investimento.id = :investimentoId
              and b.status = :status
              and b.id <> :bloqueioId
            """)
    BigDecimal somarAtivosExceto(
            @Param("investimentoId") UUID investimentoId,
            @Param("status") StatusBloqueio status,
            @Param("bloqueioId") UUID bloqueioId);

    @Query("""
            select coalesce(sum(b.valorBloqueado), 0)
            from BloqueioJudicial b
            where b.investimento.usuario.id = :usuarioId
              and b.investimento.status = :statusInvestimento
              and b.status = :statusBloqueio
            """)
    BigDecimal somarValorBloqueadoAtivoPorUsuario(
            @Param("usuarioId") UUID usuarioId,
            @Param("statusInvestimento") StatusInvestimento statusInvestimento,
            @Param("statusBloqueio") StatusBloqueio statusBloqueio);

    @Query("""
            select count(distinct b.investimento.id)
            from BloqueioJudicial b
            where b.investimento.usuario.id = :usuarioId
              and b.investimento.status = :statusInvestimento
              and b.status = :statusBloqueio
            """)
    long contarInvestimentosBloqueadosPorUsuario(
            @Param("usuarioId") UUID usuarioId,
            @Param("statusInvestimento") StatusInvestimento statusInvestimento,
            @Param("statusBloqueio") StatusBloqueio statusBloqueio);
}
