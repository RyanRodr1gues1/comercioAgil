package comercioagil.modelos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "item_venda")
public class ItemVenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idItem;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_venda")
    private Venda venda;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_produto")
    private Produtos produto;

    private int quantidade;
    private double precoUnitario;
    private double subtotal;

    public ItemVenda() {
    }

    public ItemVenda(Produtos produto, int quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
        if (produto != null) {
            this.precoUnitario = produto.getPreco();
        }
        calcularSubtotal();
    }

    public void calcularSubtotal() {
        this.subtotal = this.quantidade * this.precoUnitario;
    }

    public Long getIdItem() {
        return idItem;
    }

    public void setIdItem(Long idItem) {
        this.idItem = idItem;
    }

    public Venda getVenda() {
        return venda;
    }

    public void setVenda(Venda venda) {
        this.venda = venda;
    }

    public Produtos getProduto() {
        return produto;
    }

    public void setProduto(Produtos produto) {
        this.produto = produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}
