package backendframworks.nassal.edu.pocketbudget.dto.consulta;

import backendframworks.nassal.edu.pocketbudget.entity.TipoTransacao;

import java.math.BigDecimal;

public record TotalPorCategoriaResponse(
        Long categoriaId,
        String categoriaNome,
        TipoTransacao tipo,
        BigDecimal total,
        Long quantidade
) {
}