package backendframworks.nassal.edu.pocketbudget.service;

import backendframworks.nassal.edu.pocketbudget.dto.comum.PaginaResponse;
import backendframworks.nassal.edu.pocketbudget.dto.consulta.FiltroTransacao;
import backendframworks.nassal.edu.pocketbudget.dto.consulta.ResumoResponse;
import backendframworks.nassal.edu.pocketbudget.dto.consulta.TotalPorCategoriaResponse;
import backendframworks.nassal.edu.pocketbudget.dto.transacao.TransacaoResponse;
import backendframworks.nassal.edu.pocketbudget.entity.TipoTransacao;
import backendframworks.nassal.edu.pocketbudget.entity.Transacao;
import backendframworks.nassal.edu.pocketbudget.exception.RegraNegocioException;
import backendframworks.nassal.edu.pocketbudget.mapper.TransacaoMapper;
import backendframworks.nassal.edu.pocketbudget.repository.TransacaoRepository;
import backendframworks.nassal.edu.pocketbudget.repository.TransacaoSpecs;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ConsultaService {

    private static final int LIMITE_MAXIMO = 50;

    private final TransacaoRepository transacaoRepository;

    public ConsultaService(TransacaoRepository transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    /** Busca com filtros combinados (todos opcionais) + paginação + ordenação. */
    public PaginaResponse<TransacaoResponse> buscarTransacoes(FiltroTransacao filtro, Pageable pageable) {
        validarPeriodo(filtro.dataInicio(), filtro.dataFim());

        if (filtro.valorMin() != null && filtro.valorMax() != null
                && filtro.valorMin().compareTo(filtro.valorMax()) > 0) {
            throw new RegraNegocioException("valorMin não pode ser maior que valorMax");
        }

        Specification<Transacao> especificacao = Specification.allOf(
                TransacaoSpecs.comTipo(filtro.tipo()),
                TransacaoSpecs.daCategoria(filtro.categoriaId()),
                TransacaoSpecs.dataDe(filtro.dataInicio()),
                TransacaoSpecs.dataAte(filtro.dataFim()),
                TransacaoSpecs.valorMinimo(filtro.valorMin()),
                TransacaoSpecs.valorMaximo(filtro.valorMax()),
                TransacaoSpecs.descricaoContem(filtro.texto()));

        return PaginaResponse.de(
                transacaoRepository.findAll(especificacao, pageable).map(TransacaoMapper::toResponse));
    }

    /** Receitas, despesas e saldo de um período (padrão: mês atual). */
    public ResumoResponse resumo(LocalDate inicio, LocalDate fim) {
        LocalDate ini = inicioOuPadrao(inicio);
        LocalDate end = fimOuPadrao(fim);
        validarPeriodo(ini, end);

        BigDecimal receitas = valorOuZero(
                transacaoRepository.somarPorTipoNoPeriodo(TipoTransacao.RECEITA, ini, end));
        BigDecimal despesas = valorOuZero(
                transacaoRepository.somarPorTipoNoPeriodo(TipoTransacao.DESPESA, ini, end));

        return new ResumoResponse(ini, end, receitas, despesas, receitas.subtract(despesas));
    }

    /** Total e quantidade por categoria num período (padrão: mês atual). */
    public List<TotalPorCategoriaResponse> totalPorCategoria(LocalDate inicio, LocalDate fim) {
        LocalDate ini = inicioOuPadrao(inicio);
        LocalDate end = fimOuPadrao(fim);
        validarPeriodo(ini, end);
        return transacaoRepository.totalPorCategoria(ini, end);
    }

    /** As N maiores despesas de um período (padrão: mês atual). */
    public List<TransacaoResponse> maioresDespesas(int limite, LocalDate inicio, LocalDate fim) {
        LocalDate ini = inicioOuPadrao(inicio);
        LocalDate end = fimOuPadrao(fim);
        validarPeriodo(ini, end);

        int tamanho = Math.min(Math.max(limite, 1), LIMITE_MAXIMO);
        Pageable pagina = PageRequest.of(0, tamanho, Sort.by(Sort.Direction.DESC, "valor"));

        return transacaoRepository
                .findByTipoAndDataBetween(TipoTransacao.DESPESA, ini, end, pagina)
                .map(TransacaoMapper::toResponse)
                .getContent();
    }

    private void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new RegraNegocioException("dataInicio não pode ser depois de dataFim");
        }
    }

    private LocalDate inicioOuPadrao(LocalDate inicio) {
        return inicio != null ? inicio : YearMonth.now().atDay(1);
    }

    private LocalDate fimOuPadrao(LocalDate fim) {
        return fim != null ? fim : YearMonth.now().atEndOfMonth();
    }

    private BigDecimal valorOuZero(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }
}