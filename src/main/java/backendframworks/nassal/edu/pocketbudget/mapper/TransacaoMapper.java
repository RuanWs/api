package backendframworks.nassal.edu.pocketbudget.mapper;

import backendframworks.nassal.edu.pocketbudget.dto.transacao.TransacaoResponse;
import backendframworks.nassal.edu.pocketbudget.entity.Transacao;

public final class TransacaoMapper {

    private TransacaoMapper() {
    }

    public static TransacaoResponse toResponse(Transacao t) {
        return new TransacaoResponse(
                t.getId(),
                t.getDescricao(),
                t.getValor(),
                t.getData(),
                t.getTipo(),
                t.getCategoria().getId(),
                t.getCategoria().getNome());
    }
}