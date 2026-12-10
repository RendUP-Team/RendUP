package com.example.templatespring.repository;

import com.example.templatespring.entity.ReconciliacaoExecucao;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReconciliacaoExecucaoRepository extends JpaRepository<ReconciliacaoExecucao, UUID> {

    Page<ReconciliacaoExecucao> findAllByOrderByExecutadaEmDesc(Pageable pageable);
}
