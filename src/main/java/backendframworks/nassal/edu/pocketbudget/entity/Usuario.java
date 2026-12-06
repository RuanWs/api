package backendframworks.nassal.edu.pocketbudget.entity;

import backendframworks.nassal.edu.pocketbudget.security.Role;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

@Entity
public class Usuario {

    @Id
    private String cpf;

    private String nome;
    private String senha;

    @Enumerated(EnumType.STRING)
    private Role role;

    public Usuario() {
    }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}