package backendframworks.nassal.edu.pocketbudget.controller;

import backendframworks.nassal.edu.pocketbudget.dto.usuario.LoginRequest;
import backendframworks.nassal.edu.pocketbudget.dto.usuario.TokenResponse;
import backendframworks.nassal.edu.pocketbudget.dto.usuario.UsuarioRequest;
import backendframworks.nassal.edu.pocketbudget.dto.usuario.UsuarioResponse;
import backendframworks.nassal.edu.pocketbudget.security.AuthService;
import backendframworks.nassal.edu.pocketbudget.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AutController {

    private final UsuarioService usuarioService;
    private final AuthService authService;

    public AutController(UsuarioService usuarioService, AuthService authService) {
        this.usuarioService = usuarioService;
        this.authService = authService;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.cadastrar(request));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        return ResponseEntity.ok(new TokenResponse(token));
    }
}