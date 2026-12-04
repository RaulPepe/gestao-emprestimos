package web.gestaoemprestimos.emprestimo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import web.gestaoemprestimos.common.enums.StatusEmprestimo;
import web.gestaoemprestimos.usuario.Usuario;

/**
 * Retirada de um ou mais equipamentos por um aluno (identificado por nome e
 * matricula, sem login). Um emprestimo possui varios itens (1:N).
 */
@Entity
@Table(name = "emprestimo")
public class Emprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_requisitante", length = 100)
    private String nomeRequisitante;

    @Column(name = "matricula_requisitante", length = 50)
    private String matriculaRequisitante;

    /** Dia em que os equipamentos foram retirados. */
    @Column(name = "data_emprestimo", nullable = false)
    private LocalDate dataEmprestimo;

    /** Dia combinado para a devolucao. */
    @Column(name = "data_devolucao_prevista", nullable = false)
    private LocalDate dataDevolucaoPrevista;

    /** Momento em que o emprestimo foi registrado no sistema. */
    @Column(name = "data_solicitacao", nullable = false)
    private LocalDateTime dataSolicitacao;

    /** Momento em que os equipamentos foram devolvidos (nulo enquanto em aberto). */
    @Column(name = "data_devolucao")
    private LocalDateTime dataDevolucao;

    /** Funcionario ou administrador que liberou o emprestimo. */
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusEmprestimo status = StatusEmprestimo.EMPRESTADO;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @OneToMany(mappedBy = "emprestimo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ItemEmprestimo> itens = new ArrayList<>();

    public Emprestimo() {
    }

    public void adicionarItem(ItemEmprestimo item) {
        itens.add(item);
        item.setEmprestimo(this);
    }

    public boolean isEmAberto() {
        return status == StatusEmprestimo.EMPRESTADO;
    }

    /** Em aberto e com a data prevista de devolucao ja vencida. */
    public boolean isAtrasado() {
        return isEmAberto() && dataDevolucaoPrevista != null && dataDevolucaoPrevista.isBefore(LocalDate.now());
    }

    public long getDiasAtraso() {
        return isAtrasado() ? ChronoUnit.DAYS.between(dataDevolucaoPrevista, LocalDate.now()) : 0;
    }

    /** Texto exibido nas telas: "Em aberto", "Atrasado" ou "Devolvido". */
    public String getSituacao() {
        return isAtrasado() ? "Atrasado" : status.getDescricao();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomeRequisitante() {
        return nomeRequisitante;
    }

    public void setNomeRequisitante(String nomeRequisitante) {
        this.nomeRequisitante = nomeRequisitante;
    }

    public String getMatriculaRequisitante() {
        return matriculaRequisitante;
    }

    public void setMatriculaRequisitante(String matriculaRequisitante) {
        this.matriculaRequisitante = matriculaRequisitante;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public void setDataEmprestimo(LocalDate dataEmprestimo) {
        this.dataEmprestimo = dataEmprestimo;
    }

    public LocalDate getDataDevolucaoPrevista() {
        return dataDevolucaoPrevista;
    }

    public void setDataDevolucaoPrevista(LocalDate dataDevolucaoPrevista) {
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
    }

    public LocalDateTime getDataSolicitacao() {
        return dataSolicitacao;
    }

    public void setDataSolicitacao(LocalDateTime dataSolicitacao) {
        this.dataSolicitacao = dataSolicitacao;
    }

    public LocalDateTime getDataDevolucao() {
        return dataDevolucao;
    }

    public void setDataDevolucao(LocalDateTime dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }

    public void setStatus(StatusEmprestimo status) {
        this.status = status;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public List<ItemEmprestimo> getItens() {
        return itens;
    }

    public void setItens(List<ItemEmprestimo> itens) {
        this.itens = itens;
    }
}
