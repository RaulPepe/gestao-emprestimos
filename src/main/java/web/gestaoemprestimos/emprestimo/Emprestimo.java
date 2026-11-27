package web.gestaoemprestimos.emprestimo;

import jakarta.persistence.*;
import web.gestaoemprestimos.usuario.Usuario;
import web.gestaoemprestimos.common.enums.StatusEmprestimo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "emprestimo")
public class Emprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Dados do aluno/requisitante (sem necessidade de cadastro no sistema)
    @Column(name = "nome_requisitante", length = 100)
    private String nomeRequisitante;

    @Column(name = "matricula_requisitante", length = 50)
    private String matriculaRequisitante;

    // Datas originais (usadas no ecrã HTML)
    @Column(name = "data_emprestimo")
    private LocalDate dataEmprestimo;

    // Datas avançadas exigidas pelo Service do professor
    @Column(name = "data_solicitacao")
    private LocalDateTime dataSolicitacao;

    @Column(name = "data_aprovacao")
    private LocalDateTime dataAprovacao;

    @Column(name = "data_devolucao")
    private LocalDateTime dataDevolucao;

    // Funcionário ou Admin logado que realizou o empréstimo
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    private StatusEmprestimo status;

    private String observacoes;

    // Lista de equipamentos deste empréstimo
    @OneToMany(mappedBy = "emprestimo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ItemEmprestimo> itens = new ArrayList<>();

    public Emprestimo() {}

    public void adicionarItem(ItemEmprestimo item) {
        this.itens.add(item);
        item.setEmprestimo(this);
    }

    // ==========================================
    // GETTERS E SETTERS
    // ==========================================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNomeRequisitante() { return nomeRequisitante; }
    public void setNomeRequisitante(String nomeRequisitante) { this.nomeRequisitante = nomeRequisitante; }

    public String getMatriculaRequisitante() { return matriculaRequisitante; }
    public void setMatriculaRequisitante(String matriculaRequisitante) { this.matriculaRequisitante = matriculaRequisitante; }

    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public void setDataEmprestimo(LocalDate dataEmprestimo) { this.dataEmprestimo = dataEmprestimo; }

    public LocalDateTime getDataSolicitacao() { return dataSolicitacao; }
    public void setDataSolicitacao(LocalDateTime dataSolicitacao) { this.dataSolicitacao = dataSolicitacao; }

    public LocalDateTime getDataAprovacao() { return dataAprovacao; }
    public void setDataAprovacao(LocalDateTime dataAprovacao) { this.dataAprovacao = dataAprovacao; }

    public LocalDateTime getDataDevolucao() { return dataDevolucao; }
    public void setDataDevolucao(LocalDateTime dataDevolucao) { this.dataDevolucao = dataDevolucao; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public StatusEmprestimo getStatus() { return status; }
    public void setStatus(StatusEmprestimo status) { this.status = status; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public List<ItemEmprestimo> getItens() { return itens; }
    public void setItens(List<ItemEmprestimo> itens) { this.itens = itens; }
}