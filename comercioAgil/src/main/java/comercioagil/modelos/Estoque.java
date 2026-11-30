package comercioagil.modelos;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "estoque")
public class Estoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEstoque;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_produto")
    private Produtos produto;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(nullable = false, length = 20)
    private String tipoMovimentacao; // ENTRADA ou SAIDA

    private int quantidade;
    private int saldoAnterior;
    private int saldoAtual;

    @Column(length = 200)
    private String motivo;

    @Column(nullable = false)
    private LocalDateTime dataMovimentacao = LocalDateTime.now();

    public Estoque() {
    }

    public Estoque(Produtos produto, Usuario usuario, String tipoMovimentacao,
                   int quantidade, int saldoAnterior, int saldoAtual, String motivo) {
        this.produto = produto;
        this.usuario = usuario;
        this.tipoMovimentacao = tipoMovimentacao;
        this.quantidade = quantidade;
        this.saldoAnterior = saldoAnterior;
        this.saldoAtual = saldoAtual;
        this.motivo = motivo;
        this.dataMovimentacao = LocalDateTime.now();
    }

    public Long getIdEstoque() {
        return idEstoque;
    }

    public void setIdEstoque(Long idEstoque) {
        this.idEstoque = idEstoque;
    }

    public Produtos getProduto() {
        return produto;
    }

    public void setProduto(Produtos produto) {
        this.produto = produto;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getTipoMovimentacao() {
        return tipoMovimentacao;
    }

    public void setTipoMovimentacao(String tipoMovimentacao) {
        this.tipoMovimentacao = tipoMovimentacao;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public int getSaldoAnterior() {
        return saldoAnterior;
    }

    public void setSaldoAnterior(int saldoAnterior) {
        this.saldoAnterior = saldoAnterior;
    }

    public int getSaldoAtual() {
        return saldoAtual;
    }

    public void setSaldoAtual(int saldoAtual) {
        this.saldoAtual = saldoAtual;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public LocalDateTime getDataMovimentacao() {
        return dataMovimentacao;
    }

    public void setDataMovimentacao(LocalDateTime dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }
}
