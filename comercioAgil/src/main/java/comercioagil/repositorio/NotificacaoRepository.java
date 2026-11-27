package comercioagil.repositorio;

import comercioagil.enums.StatusNotificacao;
import comercioagil.modelos.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    List<Notificacao> findByDestinatarioIdUsuarioOrderByDataCriacaoDesc(Long idUsuario);

    List<Notificacao> findByDestinatarioIdUsuarioAndStatusOrderByDataCriacaoDesc(
            Long idUsuario, StatusNotificacao status);
}
