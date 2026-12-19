package com.example.templatespring.repository;

import com.example.templatespring.entity.JobExecucao;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobExecucaoRepository extends JpaRepository<JobExecucao, UUID> {

    Page<JobExecucao> findAllByOrderByIniciadoEmDesc(Pageable pageable);
}
