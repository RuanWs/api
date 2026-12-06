package backendframworks.nassal.edu.pocketbudget.security;

import backendframworks.nassal.edu.pocketbudget.entity.Usuario;
import backendframworks.nassal.edu.pocketbudget.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInicializador implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.cpf:}")
    private String cpf;

    @Value("${app.admin.senha:}")
    private String senha;

    public AdminInicializador(UsuarioRepository usuarioRepository,
                              PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (cpf.isBlank() || senha.isBlank() || usuarioRepository.existsById(cpf)) {
            return;
        }

        Usuario admin = new Usuario();
        admin.setCpf(cpf);
        admin.setNome("Administrador");
        admin.setSenha(passwordEncoder.encode(senha));
        admin.setRole(Role.ADMIN);
        usuarioRepository.save(admin);
    }
}