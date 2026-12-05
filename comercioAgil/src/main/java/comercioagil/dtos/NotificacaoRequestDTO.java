package comercioagil.dtos;

import comercioagil.enums.CanalNotificacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class NotificacaoRequestDTO {

    @NotNull(message = "O ID do proprietário é obrigatório.")
    private Long idProprietario;

    private Long idAlerta;

    @NotBlank(message = "O título é obrigatório.")
    private String titulo;

    @NotBlank(message = "A mensagem é obrigatória.")
    private String mensagem;

    @NotNull(message = "O canal é obrigatório.")
    private CanalNotificacao canal;

    public NotificacaoRequestDTO() {
    }

    public Long getIdProprietario() {
        return idProprietario;
    }

    public void setIdProprietario(Long idProprietario) {
        this.idProprietario = idProprietario;
    }

    public Long getIdAlerta() {
        return idAlerta;
    }

    public void setIdAlerta(Long idAlerta) {
        this.idAlerta = idAlerta;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public CanalNotificacao getCanal() {
        return canal;
    }

    public void setCanal(CanalNotificacao canal) {
        this.canal = canal;
    }
}
