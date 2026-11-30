package comercioagil.repositorio;

import comercioagil.modelos.Envio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EnvioRepository extends JpaRepository<Envio, Long> {
    List<Envio> findByStatusEnvioIgnoreCase(String statusEnvio);
    Envio findByCodigoRastreio(String codigoRastreio);
    List<Envio> findByVendaIdVenda(Long idVenda);
}
