package comercioagil.dtos;

import comercioagil.enums.CanalNotificacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificacaoRequestDTO(
        @NotNull Long idProprietario,
        Long idAlerta,
        @NotBlank String titulo,
        @NotBlank String mensagem,
        @NotNull CanalNotificacao canal
) {}
