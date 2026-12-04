package web.gestaoemprestimos.equipamento;

import org.springframework.stereotype.Component;

import web.gestaoemprestimos.core.validation.VerificadorValorUnico;
import web.gestaoemprestimos.equipamento.dto.EquipamentoRequest;

/** Garante que o numero de patrimonio nao se repita (ignorando maiusculas). */
@Component
public class PatrimonioUnicoVerificador implements VerificadorValorUnico {

    private final EquipamentoRepository equipamentoRepository;

    public PatrimonioUnicoVerificador(EquipamentoRepository equipamentoRepository) {
        this.equipamentoRepository = equipamentoRepository;
    }

    @Override
    public boolean isUnico(Object valor, Object objetoRaiz) {
        String patrimonio = valor.toString().trim();
        Long id = (objetoRaiz instanceof EquipamentoRequest request) ? request.getId() : null;
        if (id == null) {
            return !equipamentoRepository.existsByPatrimonioIgnoreCase(patrimonio);
        }
        return !equipamentoRepository.existsByPatrimonioIgnoreCaseAndIdNot(patrimonio, id);
    }
}
