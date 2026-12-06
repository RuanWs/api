package backendframworks.nassal.edu.pocketbudget.dto.transacao;

import backendframworks.nassal.edu.pocketbudget.entity.TipoTransacao;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoRequest(
        @NotBlank(message = "descrição é obrigatória")
        @Size(max = 200, message = "descrição deve ter no máximo 200 caracteres")
        String descricao,

        @NotNull(message = "valor é obrigatório")
        @Positive(message = "valor deve ser maior que zero")
        @Digits(integer = 13, fraction = 2, message = "valor aceita no máximo 2 casas decimais")
        BigDecimal valor,

        LocalDate data,

        @NotNull(message = "tipo é obrigatório (RECEITA ou DESPESA)")
        TipoTransacao tipo,

        @NotNull(message = "categoriaId é obrigatório")
        Long categoriaId
) {
}