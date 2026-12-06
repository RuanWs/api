package backendframworks.nassal.edu.pocketbudget.repository;

import backendframworks.nassal.edu.pocketbudget.entity.Categoria;
import backendframworks.nassal.edu.pocketbudget.entity.TipoTransacao;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findByTipo(TipoTransacao tipo, Sort sort);

    boolean existsByNomeIgnoreCaseAndTipo(String nome, TipoTransacao tipo);

    boolean existsByNomeIgnoreCaseAndTipoAndIdNot(String nome, TipoTransacao tipo, Long id);
}