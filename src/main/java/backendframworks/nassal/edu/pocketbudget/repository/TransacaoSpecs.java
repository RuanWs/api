package backendframworks.nassal.edu.pocketbudget.repository;

import backendframworks.nassal.edu.pocketbudget.entity.TipoTransacao;
import backendframworks.nassal.edu.pocketbudget.entity.Transacao;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class TransacaoSpecs {

    private TransacaoSpecs() {
    }

    public static Specification<Transacao> comTipo(TipoTransacao tipo) {
        return (root, query, cb) -> tipo == null ? null : cb.equal(root.get("tipo"), tipo);
    }

    public static Specification<Transacao> daCategoria(Long categoriaId) {
        return (root, query, cb) ->
                categoriaId == null ? null : cb.equal(root.get("categoria").get("id"), categoriaId);
    }

    public static Specification<Transacao> dataDe(LocalDate inicio) {
        return (root, query, cb) ->
                inicio == null ? null : cb.greaterThanOrEqualTo(root.get("data"), inicio);
    }

    public static Specification<Transacao> dataAte(LocalDate fim) {
        return (root, query, cb) ->
                fim == null ? null : cb.lessThanOrEqualTo(root.get("data"), fim);
    }

    public static Specification<Transacao> valorMinimo(BigDecimal min) {
        return (root, query, cb) ->
                min == null ? null : cb.greaterThanOrEqualTo(root.get("valor"), min);
    }

    public static Specification<Transacao> valorMaximo(BigDecimal max) {
        return (root, query, cb) ->
                max == null ? null : cb.lessThanOrEqualTo(root.get("valor"), max);
    }

    public static Specification<Transacao> descricaoContem(String texto) {
        return (root, query, cb) -> (texto == null || texto.isBlank())
                ? null
                : cb.like(cb.lower(root.get("descricao")), "%" + texto.trim().toLowerCase() + "%");
    }
}