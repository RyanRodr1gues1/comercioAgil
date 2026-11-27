package comercioagil.dtos;

import comercioagil.enums.CanalNotificacao;
import comercioagil.enums.StatusNotificacao;
import comercioagil.modelos.Notificacao;

import java.time.LocalDateTime;

public record NotificacaoResponseDTO(
        Long idNotificacao,
        String titulo,
        String mensagem,
        CanalNotificacao canal,
        StatusNotificacao status,
        LocalDateTime dataCriacao,
        LocalDateTime dataLeitura
) {
    public static NotificacaoResponseDTO fromEntity(Notificacao n) {
        return new NotificacaoResponseDTO(
                n.getIdNotificacao(),
                n.getTitulo(),
                n.getMensagem(),
                n.getCanal(),
                n.getStatus(),
                n.getDataCriacao(),
                n.getDataLeitura()
        );
    }
}
