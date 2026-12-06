package backendframworks.nassal.edu.pocketbudget.service;

import backendframworks.nassal.edu.pocketbudget.dto.categoria.CategoriaRequest;
import backendframworks.nassal.edu.pocketbudget.dto.categoria.CategoriaResponse;
import backendframworks.nassal.edu.pocketbudget.entity.Categoria;
import backendframworks.nassal.edu.pocketbudget.entity.TipoTransacao;
import backendframworks.nassal.edu.pocketbudget.exception.RecursoNaoEncontradoException;
import backendframworks.nassal.edu.pocketbudget.exception.RegraNegocioException;
import backendframworks.nassal.edu.pocketbudget.repository.CategoriaRepository;
import backendframworks.nassal.edu.pocketbudget.repository.TransacaoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final TransacaoRepository transacaoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            TransacaoRepository transacaoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.transacaoRepository = transacaoRepository;
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest request) {
        String nome = request.nome().trim();

        if (categoriaRepository.existsByNomeIgnoreCaseAndTipo(nome, request.tipo())) {
            throw new RegraNegocioException(
                    "Já existe uma categoria '" + nome + "' do tipo " + request.tipo());
        }

        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        categoria.setTipo(request.tipo());
        return toResponse(categoriaRepository.save(categoria));
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar(TipoTransacao tipo) {
        Sort ordem = Sort.by("nome");
        List<Categoria> categorias = (tipo == null)
                ? categoriaRepository.findAll(ordem)
                : categoriaRepository.findByTipo(tipo, ordem);
        return categorias.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public CategoriaResponse atualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscarEntidade(id);
        String nome = request.nome().trim();

        if (categoriaRepository.existsByNomeIgnoreCaseAndTipoAndIdNot(nome, request.tipo(), id)) {
            throw new RegraNegocioException(
                    "Já existe uma categoria '" + nome + "' do tipo " + request.tipo());
        }

        boolean mudouTipo = categoria.getTipo() != request.tipo();
        if (mudouTipo && transacaoRepository.existsByCategoriaId(id)) {
            throw new RegraNegocioException(
                    "Não é possível mudar o tipo de uma categoria que já possui transações");
        }

        categoria.setNome(nome);
        categoria.setTipo(request.tipo());
        return toResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public void deletar(Long id) {
        Categoria categoria = buscarEntidade(id);

        if (transacaoRepository.existsByCategoriaId(id)) {
            throw new RegraNegocioException(
                    "Não é possível excluir uma categoria que possui transações");
        }

        categoriaRepository.delete(categoria);
    }

    @Transactional(readOnly = true)
    public Categoria buscarEntidade(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria " + id + " não encontrada"));
    }

    private CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome(), categoria.getTipo());
    }
}