package comercioagil.modelos;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "envio")
public class Envio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEnvio;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_venda")
    private Venda venda;

    @Column(nullable = false, length = 120)
    private String destinatario;

    @Column(nullable = false, length = 250)
    private String enderecoEntrega;

    @Column(length = 80)
    private String cidade;

    @Column(length = 15)
    private String cep;

    @Column(length = 60)
    private String transportadora;

    @Column(length = 60)
    private String codigoRastreio;

    private double valorFrete = 0.0;

    @Column(nullable = false, length = 30)
    private String statusEnvio = "PREPARANDO";

    private LocalDateTime dataPostagem;
    private LocalDateTime dataEntrega;

    public Envio() {
    }

    public void despachar(String codigoRastreio) {
        this.codigoRastreio = codigoRastreio;
        this.statusEnvio = "ENVIADO";
        this.dataPostagem = LocalDateTime.now();
    }

    public void confirmarEntrega() {
        this.statusEnvio = "ENTREGUE";
        this.dataEntrega = LocalDateTime.now();
    }

    public void cancelar() {
        this.statusEnvio = "CANCELADO";
    }

    public Long getIdEnvio() {
        return idEnvio;
    }

    public void setIdEnvio(Long idEnvio) {
        this.idEnvio = idEnvio;
    }

    public Venda getVenda() {
        return venda;
    }

    public void setVenda(Venda venda) {
        this.venda = venda;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        this.destinatario = destinatario;
    }

    public String getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public void setEnderecoEntrega(String enderecoEntrega) {
        this.enderecoEntrega = enderecoEntrega;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getTransportadora() {
        return transportadora;
    }

    public void setTransportadora(String transportadora) {
        this.transportadora = transportadora;
    }

    public String getCodigoRastreio() {
        return codigoRastreio;
    }

    public void setCodigoRastreio(String codigoRastreio) {
        this.codigoRastreio = codigoRastreio;
    }

    public double getValorFrete() {
        return valorFrete;
    }

    public void setValorFrete(double valorFrete) {
        this.valorFrete = valorFrete;
    }

    public String getStatusEnvio() {
        return statusEnvio;
    }

    public void setStatusEnvio(String statusEnvio) {
        this.statusEnvio = statusEnvio;
    }

    public LocalDateTime getDataPostagem() {
        return dataPostagem;
    }

    public void setDataPostagem(LocalDateTime dataPostagem) {
        this.dataPostagem = dataPostagem;
    }

    public LocalDateTime getDataEntrega() {
        return dataEntrega;
    }

    public void setDataEntrega(LocalDateTime dataEntrega) {
        this.dataEntrega = dataEntrega;
    }
}
