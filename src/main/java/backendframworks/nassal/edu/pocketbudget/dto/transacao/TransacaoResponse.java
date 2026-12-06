package backendframworks.nassal.edu.pocketbudget.dto.transacao;

import backendframworks.nassal.edu.pocketbudget.entity.TipoTransacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoResponse(
        Long id,
        String descricao,
        BigDecimal valor,
        LocalDate data,
        TipoTransacao tipo,
        Long categoriaId,
        String categoriaNome
) {
}