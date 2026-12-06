package backendframworks.nassal.edu.pocketbudget.repository;

import backendframworks.nassal.edu.pocketbudget.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository

            extends JpaRepository<Usuario, String>{



        Optional<Usuario> findByCpf(String cpf);

    }



