package comercioagil.repositorio;

import comercioagil.modelos.Produtos;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProdutosRepository extends JpaRepository<Produtos, Long> {
    Produtos findByNomeIgnoreCase(String nome);
    List<Produtos> findByNomeContainingIgnoreCase(String nome);
    List<Produtos> findByCategoriaIgnoreCase(String categoria);
}
