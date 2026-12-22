package com.example.templatespring.repository;

import com.example.templatespring.entity.ConsultaInvestimentoAdministrativo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultaInvestimentoAdministrativoRepository
        extends JpaRepository<ConsultaInvestimentoAdministrativo, UUID> {
}
