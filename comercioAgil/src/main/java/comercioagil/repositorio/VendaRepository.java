package comercioagil.repositorio;

import comercioagil.modelos.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VendaRepository extends JpaRepository<Venda, Long> {
    List<Venda> findByStatusVendaIgnoreCase(String statusVenda);
    List<Venda> findByNomeClienteContainingIgnoreCase(String nomeCliente);
}
