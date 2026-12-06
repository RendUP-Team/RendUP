package com.example.templatespring.repository;

import com.example.templatespring.entity.MovimentacaoSaldo;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MovimentacaoSaldoRepository extends JpaRepository<MovimentacaoSaldo, UUID> {

    List<MovimentacaoSaldo> findByInvestimentoIdOrderByDataMovimentacaoDesc(UUID investimentoId);

    List<MovimentacaoSaldo> findByUsuarioIdOrderByDataMovimentacaoAsc(UUID usuarioId);

    Page<MovimentacaoSaldo> findByInvestimentoIdAndUsuarioIdOrderByDataMovimentacaoDesc(
            UUID investimentoId, UUID usuarioId, Pageable pageable);

    Page<MovimentacaoSaldo> findByInvestimentoIdOrderByDataMovimentacaoDesc(
            UUID investimentoId, Pageable pageable);
}
