package backendframworks.nassal.edu.pocketbudget.controller;

import backendframworks.nassal.edu.pocketbudget.dto.comum.PaginaResponse;
import backendframworks.nassal.edu.pocketbudget.dto.consulta.FiltroTransacao;
import backendframworks.nassal.edu.pocketbudget.dto.consulta.ResumoResponse;
import backendframworks.nassal.edu.pocketbudget.dto.consulta.TotalPorCategoriaResponse;
import backendframworks.nassal.edu.pocketbudget.dto.transacao.TransacaoResponse;
import backendframworks.nassal.edu.pocketbudget.entity.TipoTransacao;
import backendframworks.nassal.edu.pocketbudget.service.ConsultaService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/consultas")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @GetMapping("/transacoes")
    public PaginaResponse<TransacaoResponse> buscarTransacoes(
            @RequestParam(required = false) TipoTransacao tipo,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) BigDecimal valorMin,
            @RequestParam(required = false) BigDecimal valorMax,
            @RequestParam(required = false) String texto,
            @PageableDefault(size = 10, sort = "data", direction = Sort.Direction.DESC) Pageable pageable) {

        FiltroTransacao filtro = new FiltroTransacao(
                tipo, categoriaId, dataInicio, dataFim, valorMin, valorMax, texto);
        return consultaService.buscarTransacoes(filtro, pageable);
    }

    @GetMapping("/resumo")
    public ResumoResponse resumo(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return consultaService.resumo(inicio, fim);
    }

    @GetMapping("/por-categoria")
    public List<TotalPorCategoriaResponse> porCategoria(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return consultaService.totalPorCategoria(inicio, fim);
    }

    @GetMapping("/maiores-despesas")
    public List<TransacaoResponse> maioresDespesas(
            @RequestParam(defaultValue = "5") int limite,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return consultaService.maioresDespesas(limite, inicio, fim);
    }
}