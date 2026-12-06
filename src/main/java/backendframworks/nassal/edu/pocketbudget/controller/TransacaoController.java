package backendframworks.nassal.edu.pocketbudget.controller;

import backendframworks.nassal.edu.pocketbudget.dto.comum.PaginaResponse;
import backendframworks.nassal.edu.pocketbudget.dto.transacao.TransacaoRequest;
import backendframworks.nassal.edu.pocketbudget.dto.transacao.TransacaoResponse;
import backendframworks.nassal.edu.pocketbudget.service.TransacaoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springdoc.core.annotations.ParameterObject;

import java.net.URI;

@RestController
@RequestMapping("/api/transacoes")
public class TransacaoController {

    private final TransacaoService transacaoService;

    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @PostMapping
    public ResponseEntity<TransacaoResponse> criar(@Valid @RequestBody TransacaoRequest request) {
        TransacaoResponse criada = transacaoService.criar(request);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(local).body(criada);
    }

    @GetMapping
    public PaginaResponse<TransacaoResponse> listar(
            @ParameterObject
            @PageableDefault(size = 10, sort = "data", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return transacaoService.listar(pageable);
    }

    @GetMapping("/{id}")
    public TransacaoResponse buscarPorId(@PathVariable Long id) {
        return transacaoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public TransacaoResponse atualizar(@PathVariable Long id,
                                       @Valid @RequestBody TransacaoRequest request) {
        return transacaoService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        transacaoService.deletar(id);
    }
}