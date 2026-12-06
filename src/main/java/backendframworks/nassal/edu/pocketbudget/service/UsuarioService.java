package backendframworks.nassal.edu.pocketbudget.service;

import backendframworks.nassal.edu.pocketbudget.dto.usuario.UsuarioRequest;
import backendframworks.nassal.edu.pocketbudget.dto.usuario.UsuarioResponse;
import backendframworks.nassal.edu.pocketbudget.entity.Usuario;
import backendframworks.nassal.edu.pocketbudget.exception.RecursoNaoEncontradoException;
import backendframworks.nassal.edu.pocketbudget.exception.RegraNegocioException;
import backendframworks.nassal.edu.pocketbudget.repository.UsuarioRepository;
import backendframworks.nassal.edu.pocketbudget.security.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final PasswordEncoder passwordEncoder;
    private final UsuarioRepository usuarioRepository;

    public UsuarioService(PasswordEncoder passwordEncoder, UsuarioRepository usuarioRepository) {
        this.passwordEncoder = passwordEncoder;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public UsuarioResponse cadastrar(UsuarioRequest request) {
        if (usuarioRepository.existsById(request.cpf())) {
            throw new RegraNegocioException("Já existe um usuário com esse CPF");
        }

        Usuario usuario = new Usuario();
        usuario.setCpf(request.cpf());
        usuario.setNome(request.nome().trim());
        usuario.setSenha(passwordEncoder.encode(request.senha()));
        usuario.setRole(Role.USER);

        return toResponse(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public UsuarioResponse atualizar(String cpf, UsuarioRequest request) {
        Usuario usuario = buscarEntidade(cpf);

        // o CPF é a chave primária: não muda. Só nome e senha.
        usuario.setNome(request.nome().trim());
        usuario.setSenha(passwordEncoder.encode(request.senha()));

        return toResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public void deletar(String cpf) {
        usuarioRepository.delete(buscarEntidade(cpf));
    }

    private Usuario buscarEntidade(String cpf) {
        return usuarioRepository.findById(cpf)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Usuário " + cpf + " não encontrado"));
    }

    private UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(usuario.getNome(), usuario.getCpf());
    }
}