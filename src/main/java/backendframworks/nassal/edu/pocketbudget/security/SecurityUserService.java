package backendframworks.nassal.edu.pocketbudget.security;

import backendframworks.nassal.edu.pocketbudget.entity.Usuario;
import backendframworks.nassal.edu.pocketbudget.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;


@Service
public class SecurityUserService


            implements UserDetailsService {

        @Autowired
        private UsuarioRepository usuarioRepository;

        @Override
        public UserDetails loadUserByUsername (String cpf)
                throws UsernameNotFoundException {

            Usuario usuario = usuarioRepository
                    .findByCpf(cpf)
                    .orElseThrow(() ->
                            new UsernameNotFoundException(
                                    "Usuário não encontrado"
                            )
                    );

            return User.builder()
                    .username(usuario.getCpf())
                    .password(usuario.getSenha())
                    .roles(usuario.getRole().name())
                    .build();
        }


    }
