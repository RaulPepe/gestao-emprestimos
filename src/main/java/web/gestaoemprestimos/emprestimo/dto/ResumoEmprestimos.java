package web.gestaoemprestimos.emprestimo.dto;

/** Totais exibidos no topo da tela de emprestimos. */
public class ResumoEmprestimos {

    private final long emAberto;
    private final long atrasados;
    private final long devolvidos;
    private final long equipamentosDisponiveis;

    public ResumoEmprestimos(long emAberto, long atrasados, long devolvidos, long equipamentosDisponiveis) {
        this.emAberto = emAberto;
        this.atrasados = atrasados;
        this.devolvidos = devolvidos;
        this.equipamentosDisponiveis = equipamentosDisponiveis;
    }

    public long getEmAberto() {
        return emAberto;
    }

    public long getAtrasados() {
        return atrasados;
    }

    public long getDevolvidos() {
        return devolvidos;
    }

    public long getEquipamentosDisponiveis() {
        return equipamentosDisponiveis;
    }
}
