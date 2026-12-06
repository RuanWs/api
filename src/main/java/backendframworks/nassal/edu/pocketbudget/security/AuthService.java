package backendframworks.nassal.edu.pocketbudget.security;

import backendframworks.nassal.edu.pocketbudget.dto.usuario.LoginRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {


        private final AuthenticationManager authenticationManager;
        private final JwtSecurity jwtSecurity;
        public AuthService(AuthenticationManager authenticationManager,JwtSecurity jwtSecurity) {
            this.authenticationManager = authenticationManager;
            this.jwtSecurity=jwtSecurity;
        }

        public String login(LoginRequest request) {

            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(
                            request.cpf(),
                            request.senha()
                    );
            Authentication autenticado =
            authenticationManager.authenticate(authentication);
            return jwtSecurity.generateToken(autenticado);
        }
    }

