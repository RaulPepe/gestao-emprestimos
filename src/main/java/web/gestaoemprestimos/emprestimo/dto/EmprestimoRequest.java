package web.gestaoemprestimos.emprestimo.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class EmprestimoRequest {

    @NotNull(message = "O solicitante é obrigatório.")
    private Long usuarioId;

    @NotEmpty(message = "Selecione pelo menos um equipamento.")
    private List<Long> equipamentosIds;

    // Getters e Setters
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public List<Long> getEquipamentosIds() { return equipamentosIds; }
    public void setEquipamentosIds(List<Long> equipamentosIds) { this.equipamentosIds = equipamentosIds; }
}