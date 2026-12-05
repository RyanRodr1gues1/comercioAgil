package comercioagil.dtos;

import comercioagil.enums.CanalNotificacao;
import comercioagil.enums.StatusNotificacao;
import comercioagil.modelos.Notificacao;

import java.time.LocalDateTime;

public class NotificacaoResponseDTO {

    private Long idNotificacao;
    private String titulo;
    private String mensagem;
    private CanalNotificacao canal;
    private StatusNotificacao status;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataLeitura;

    public NotificacaoResponseDTO() {
    }

    public NotificacaoResponseDTO(Long idNotificacao, String titulo, String mensagem,
                                  CanalNotificacao canal, StatusNotificacao status,
                                  LocalDateTime dataCriacao, LocalDateTime dataLeitura) {
        this.idNotificacao = idNotificacao;
        this.titulo = titulo;
        this.mensagem = mensagem;
        this.canal = canal;
        this.status = status;
        this.dataCriacao = dataCriacao;
        this.dataLeitura = dataLeitura;
    }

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

    public Long getIdNotificacao() {
        return idNotificacao;
    }

    public void setIdNotificacao(Long idNotificacao) {
        this.idNotificacao = idNotificacao;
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

    public StatusNotificacao getStatus() {
        return status;
    }

    public void setStatus(StatusNotificacao status) {
        this.status = status;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getDataLeitura() {
        return dataLeitura;
    }

    public void setDataLeitura(LocalDateTime dataLeitura) {
        this.dataLeitura = dataLeitura;
    }
}
