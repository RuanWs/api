package backendframworks.nassal.edu.pocketbudget.dto.consulta;

import backendframworks.nassal.edu.pocketbudget.entity.TipoTransacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FiltroTransacao(
        TipoTransacao tipo,
        Long categoriaId,
        LocalDate dataInicio,
        LocalDate dataFim,
        BigDecimal valorMin,
        BigDecimal valorMax,
        String texto
) {
}