package backendframworks.nassal.edu.pocketbudget.dto.categoria;

import backendframworks.nassal.edu.pocketbudget.entity.TipoTransacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank(message = "nome é obrigatório")
        @Size(max = 100, message = "nome deve ter no máximo 100 caracteres")
        String nome,

        @NotNull(message = "tipo é obrigatório (RECEITA ou DESPESA)")
        TipoTransacao tipo
) {
}