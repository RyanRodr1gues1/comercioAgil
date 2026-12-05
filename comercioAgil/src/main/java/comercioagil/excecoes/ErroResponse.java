package comercioagil.excecoes;

import java.time.LocalDateTime;

public class ErroResponse {

    private int status;
    private String tipo;
    private String erro;
    private String mensagem;
    private LocalDateTime dataHora;

    public ErroResponse() {
    }

    public ErroResponse(int status, String tipo, String erro) {
        this.status = status;
        this.tipo = tipo;
        this.erro = erro;
        this.mensagem = erro;
        this.dataHora = LocalDateTime.now();
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getErro() {
        return erro;
    }

    public void setErro(String erro) {
        this.erro = erro;
        this.mensagem = erro;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }
}
