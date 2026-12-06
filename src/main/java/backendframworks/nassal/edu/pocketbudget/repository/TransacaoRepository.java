package backendframworks.nassal.edu.pocketbudget.repository;

import backendframworks.nassal.edu.pocketbudget.dto.consulta.TotalPorCategoriaResponse;
import backendframworks.nassal.edu.pocketbudget.entity.TipoTransacao;
import backendframworks.nassal.edu.pocketbudget.entity.Transacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransacaoRepository
        extends JpaRepository<Transacao, Long>, JpaSpecificationExecutor<Transacao> {

    boolean existsByCategoriaId(Long categoriaId);

    @Override
    @EntityGraph(attributePaths = "categoria")
    Page<Transacao> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "categoria")
    Page<Transacao> findAll(Specification<Transacao> spec, Pageable pageable);

    @EntityGraph(attributePaths = "categoria")
    Page<Transacao> findByTipoAndDataBetween(TipoTransacao tipo, LocalDate inicio, LocalDate fim, Pageable pageable);

    @Query("""
            select sum(t.valor) from Transacao t
            where t.tipo = :tipo and t.data between :inicio and :fim
            """)
    BigDecimal somarPorTipoNoPeriodo(@Param("tipo") TipoTransacao tipo,
                                     @Param("inicio") LocalDate inicio,
                                     @Param("fim") LocalDate fim);

    @Query("""
            select new backendframworks.nassal.edu.pocketbudget.dto.consulta.TotalPorCategoriaResponse(
                c.id, c.nome, c.tipo, sum(t.valor), count(t))
            from Transacao t join t.categoria c
            where t.data between :inicio and :fim
            group by c.id, c.nome, c.tipo
            order by sum(t.valor) desc
            """)
    List<TotalPorCategoriaResponse> totalPorCategoria(@Param("inicio") LocalDate inicio,
                                                      @Param("fim") LocalDate fim);
}
