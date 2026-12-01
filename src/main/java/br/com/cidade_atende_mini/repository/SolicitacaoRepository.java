
package br.com.cidade_atende_mini.repository;

import br.com.cidade_atende_mini.model.Solicitacao;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SolicitacaoRepository extends JpaRepository<Solicitacao, Integer> {

    List<Solicitacao> findByStatusIgnoreCase(String status);

    List<Solicitacao> findByStatusIn(List<String> statuses);

    List<Solicitacao> findByUsuario_IdOrderByDataAberturaDesc(Long usuarioId);

@Query("""
    SELECT s FROM Solicitacao s
    WHERE (:prioridade IS NULL OR s.prioridade = :prioridade)
    AND (:tipo IS NULL OR LOWER(s.titulo) LIKE LOWER(CONCAT('%', :tipo, '%')))
    AND (:dataInicio IS NULL OR s.dataAbertura >= :dataInicio)
    AND (:dataFim IS NULL OR s.dataAbertura <= :dataFim)
    ORDER BY s.dataAbertura DESC
    """)
List<Solicitacao> filtrarSolicitacoes(
    @Param("prioridade") Integer prioridade,
    @Param("tipo") String tipo,
    @Param("dataInicio") LocalDateTime dataInicio,
    @Param("dataFim") LocalDateTime dataFim
);

}
