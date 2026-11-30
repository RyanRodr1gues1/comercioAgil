package comercioagil.repositorio;

import comercioagil.modelos.Estoque;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EstoqueRepository extends JpaRepository<Estoque, Long> {
    List<Estoque> findByProdutoIdOrderByDataMovimentacaoDesc(Long idProduto);
    List<Estoque> findByTipoMovimentacaoIgnoreCase(String tipoMovimentacao);
}
