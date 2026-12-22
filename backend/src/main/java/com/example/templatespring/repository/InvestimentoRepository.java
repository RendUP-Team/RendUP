package com.example.templatespring.repository;

import com.example.templatespring.entity.Investimento;
import com.example.templatespring.entity.enums.StatusInvestimento;
import com.example.templatespring.entity.enums.TipoNotificacao;
import com.example.templatespring.entity.enums.TipoProduto;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import static jakarta.persistence.LockModeType.PESSIMISTIC_WRITE;

public interface InvestimentoRepository extends JpaRepository<Investimento, UUID> {

    @Query("select i from Investimento i join fetch i.produtoFinanceiro where i.status = :status")
    List<Investimento> findByStatus(@Param("status") StatusInvestimento status);

    List<Investimento> findByUsuarioIdAndStatusOrderByCreatedAtDesc(UUID usuarioId, StatusInvestimento status);

    List<Investimento> findByUsuarioIdAndStatus(UUID usuarioId, StatusInvestimento status);

    Optional<Investimento> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    @Query(value = """
            select i from Investimento i
            join i.produtoFinanceiro p
            where i.usuario.id = :usuarioId
              and (:status is null or i.status = :status)
              and (:tipoProduto is null or p.tipoProduto = :tipoProduto)
              and (:nomeProduto is null or lower(p.nome) like lower(concat('%', cast(:nomeProduto as string), '%')))
            """,
            countQuery = """
            select count(i) from Investimento i
            join i.produtoFinanceiro p
            where i.usuario.id = :usuarioId
              and (:status is null or i.status = :status)
              and (:tipoProduto is null or p.tipoProduto = :tipoProduto)
              and (:nomeProduto is null or lower(p.nome) like lower(concat('%', cast(:nomeProduto as string), '%')))
            """)
    Page<Investimento> buscarConsultaPorUsuario(
            @Param("usuarioId") UUID usuarioId,
            @Param("status") StatusInvestimento status,
            @Param("tipoProduto") TipoProduto tipoProduto,
            @Param("nomeProduto") String nomeProduto,
            Pageable pageable);

    @Query(value = """
            select i from Investimento i
            join i.produtoFinanceiro p
            where (:status is null or i.status = :status)
              and (:tipoProduto is null or p.tipoProduto = :tipoProduto)
              and (:nomeProduto is null or lower(p.nome) like lower(concat('%', cast(:nomeProduto as string), '%')))
              and (:usuario is null or lower(i.usuario.nome) like lower(concat('%', cast(:usuario as string), '%'))
                   or lower(i.usuario.email) like lower(concat('%', cast(:usuario as string), '%')))
              and (:vencimentoAte is null or (i.dataVencimento is not null and i.dataVencimento <= :vencimentoAte))
              and (:bloqueado is null or i.bloqueado = :bloqueado)
              and (:falha is null or (:falha = true and exists (
                   select n.id from Notificacao n
                   where n.usuario.id = i.usuario.id
                     and n.tipo = :tipoFalha
                     and n.contexto like concat('%investimentoId=', cast(i.id as string), '%')))
                   or (:falha = false and not exists (
                   select n.id from Notificacao n
                   where n.usuario.id = i.usuario.id
                     and n.tipo = :tipoFalha
                     and n.contexto like concat('%investimentoId=', cast(i.id as string), '%'))))
            """,
            countQuery = """
            select count(i) from Investimento i
            join i.produtoFinanceiro p
            where (:status is null or i.status = :status)
              and (:tipoProduto is null or p.tipoProduto = :tipoProduto)
              and (:nomeProduto is null or lower(p.nome) like lower(concat('%', cast(:nomeProduto as string), '%')))
              and (:usuario is null or lower(i.usuario.nome) like lower(concat('%', cast(:usuario as string), '%'))
                   or lower(i.usuario.email) like lower(concat('%', cast(:usuario as string), '%')))
              and (:vencimentoAte is null or (i.dataVencimento is not null and i.dataVencimento <= :vencimentoAte))
              and (:bloqueado is null or i.bloqueado = :bloqueado)
              and (:falha is null or (:falha = true and exists (
                   select n.id from Notificacao n
                   where n.usuario.id = i.usuario.id
                     and n.tipo = :tipoFalha
                     and n.contexto like concat('%investimentoId=', cast(i.id as string), '%')))
                   or (:falha = false and not exists (
                   select n.id from Notificacao n
                   where n.usuario.id = i.usuario.id
                     and n.tipo = :tipoFalha
                     and n.contexto like concat('%investimentoId=', cast(i.id as string), '%'))))
            """)
    Page<Investimento> buscarConsultaAdministrativa(
            @Param("status") StatusInvestimento status,
            @Param("tipoProduto") TipoProduto tipoProduto,
            @Param("nomeProduto") String nomeProduto,
            @Param("usuario") String usuario,
            @Param("vencimentoAte") LocalDate vencimentoAte,
            @Param("bloqueado") Boolean bloqueado,
            @Param("falha") Boolean falha,
            @Param("tipoFalha") TipoNotificacao tipoFalha,
            Pageable pageable);

    @Lock(PESSIMISTIC_WRITE)
    @Query("select i from Investimento i where i.id = :id")
    Optional<Investimento> findByIdForUpdate(@Param("id") UUID id);
}
