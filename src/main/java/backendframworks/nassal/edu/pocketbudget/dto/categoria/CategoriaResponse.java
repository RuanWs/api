package backendframworks.nassal.edu.pocketbudget.dto.categoria;

import backendframworks.nassal.edu.pocketbudget.entity.TipoTransacao;

public record CategoriaResponse(
        Long id,
        String nome,
        TipoTransacao tipo
) {
}