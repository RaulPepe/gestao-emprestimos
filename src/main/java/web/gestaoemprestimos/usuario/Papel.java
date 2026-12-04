package web.gestaoemprestimos.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Perfil de acesso: ROLE_ADMIN ou ROLE_FUNCIONARIO. */
@Entity
@Table(name = "papel")
public class Papel {

    public static final String ADMIN = "ROLE_ADMIN";
    public static final String FUNCIONARIO = "ROLE_FUNCIONARIO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String nome;

    /** Texto exibido nas telas. */
    public String getDescricao() {
        if (ADMIN.equals(nome)) {
            return "Administrador - acesso total";
        }
        if (FUNCIONARIO.equals(nome)) {
            return "Funcionário - empréstimos e relatório";
        }
        return nome;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
