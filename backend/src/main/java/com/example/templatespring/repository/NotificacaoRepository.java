package com.example.templatespring.repository;

import com.example.templatespring.entity.Notificacao;
import com.example.templatespring.entity.enums.TipoNotificacao;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacaoRepository extends JpaRepository<Notificacao, UUID> {

    Page<Notificacao> findByUsuarioIdOrderByCriadaEmDesc(UUID usuarioId, Pageable pageable);

    long countByUsuarioIdAndLidaFalse(UUID usuarioId);

    Optional<Notificacao> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    Optional<Notificacao> findByUsuarioIdAndChaveEvento(UUID usuarioId, String chaveEvento);

    boolean existsByUsuarioIdAndTipoAndContextoContaining(
            UUID usuarioId, TipoNotificacao tipo, String contexto);
}
