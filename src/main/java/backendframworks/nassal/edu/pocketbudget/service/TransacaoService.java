package backendframworks.nassal.edu.pocketbudget.service;

import backendframworks.nassal.edu.pocketbudget.dto.comum.PaginaResponse;
import backendframworks.nassal.edu.pocketbudget.dto.transacao.TransacaoRequest;
import backendframworks.nassal.edu.pocketbudget.dto.transacao.TransacaoResponse;
import backendframworks.nassal.edu.pocketbudget.entity.Categoria;
import backendframworks.nassal.edu.pocketbudget.entity.Transacao;
import backendframworks.nassal.edu.pocketbudget.exception.RecursoNaoEncontradoException;
import backendframworks.nassal.edu.pocketbudget.exception.RegraNegocioException;
import backendframworks.nassal.edu.pocketbudget.mapper.TransacaoMapper;
import backendframworks.nassal.edu.pocketbudget.repository.TransacaoRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final CategoriaService categoriaService;

    public TransacaoService(TransacaoRepository transacaoRepository,
                            CategoriaService categoriaService) {
        this.transacaoRepository = transacaoRepository;
        this.categoriaService = categoriaService;
    }

    @Transactional
    public TransacaoResponse criar(TransacaoRequest request) {
        Transacao transacao = new Transacao();
        preencher(transacao, request);
        return TransacaoMapper.toResponse(transacaoRepository.save(transacao));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<TransacaoResponse> listar(Pageable pageable) {
        return PaginaResponse.de(
                transacaoRepository.findAll(pageable).map(TransacaoMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public TransacaoResponse buscarPorId(Long id) {
        return TransacaoMapper.toResponse(buscarEntidade(id));
    }

    @Transactional
    public TransacaoResponse atualizar(Long id, TransacaoRequest request) {
        Transacao transacao = buscarEntidade(id);
        preencher(transacao, request);
        return TransacaoMapper.toResponse(transacaoRepository.save(transacao));
    }

    @Transactional
    public void deletar(Long id) {
        transacaoRepository.delete(buscarEntidade(id));
    }

    private Transacao buscarEntidade(Long id) {
        return transacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Transação " + id + " não encontrada"));
    }

    /** Aplica o request na entidade, validando a regra tipo x categoria. */
    private void preencher(Transacao transacao, TransacaoRequest request) {
        Categoria categoria = categoriaService.buscarEntidade(request.categoriaId());

        if (categoria.getTipo() != request.tipo()) {
            throw new RegraNegocioException(
                    "Transação do tipo " + request.tipo() + " não pode usar a categoria '"
                            + categoria.getNome() + "' (tipo " + categoria.getTipo() + ")");
        }

        transacao.setDescricao(request.descricao().trim());
        transacao.setValor(request.valor());
        transacao.setTipo(request.tipo());
        transacao.setCategoria(categoria);

        if (request.data() != null) {
            transacao.setData(request.data());
        } else if (transacao.getData() == null) {
            transacao.setData(LocalDate.now());
        }
    }
}