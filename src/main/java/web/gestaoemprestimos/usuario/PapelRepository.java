package web.gestaoemprestimos.usuario;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PapelRepository extends JpaRepository<Papel, Long> {

    Optional<Papel> findByNome(String nome);

    List<Papel> findByNomeInOrderByNomeAsc(Collection<String> nomes);
}
