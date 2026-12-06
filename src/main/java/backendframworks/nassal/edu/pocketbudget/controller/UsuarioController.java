package backendframworks.nassal.edu.pocketbudget.controller;

import backendframworks.nassal.edu.pocketbudget.dto.usuario.UsuarioRequest;
import backendframworks.nassal.edu.pocketbudget.dto.usuario.UsuarioResponse;
import backendframworks.nassal.edu.pocketbudget.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ADMIN")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @PutMapping("/{cpf}")
    public UsuarioResponse atualizar(@PathVariable String cpf,
                                     @Valid @RequestBody UsuarioRequest request) {
        return usuarioService.atualizar(cpf, request);
    }

    @DeleteMapping("/{cpf}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable String cpf) {
        usuarioService.deletar(cpf);
    }
}