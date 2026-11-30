package comercioagil.modelos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RelatorioVendas {

    private LocalDate dataInicio;
    private LocalDate dataFim;
    private int totalVendasConcluidas;
    private int totalVendasCanceladas;
    private int quantidadeItensVendidos;
    private double faturamentoTotal;
    private double ticketMedio;
    private String produtoMaisVendido;
    private List<Venda> vendas = new ArrayList<>();

    public RelatorioVendas() {
    }

    public RelatorioVendas(LocalDate dataInicio, LocalDate dataFim) {
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    public void calcularTicketMedio() {
        if (this.totalVendasConcluidas > 0) {
            this.ticketMedio = this.faturamentoTotal / this.totalVendasConcluidas;
        } else {
            this.ticketMedio = 0.0;
        }
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public int getTotalVendasConcluidas() {
        return totalVendasConcluidas;
    }

    public void setTotalVendasConcluidas(int totalVendasConcluidas) {
        this.totalVendasConcluidas = totalVendasConcluidas;
    }

    public int getTotalVendasCanceladas() {
        return totalVendasCanceladas;
    }

    public void setTotalVendasCanceladas(int totalVendasCanceladas) {
        this.totalVendasCanceladas = totalVendasCanceladas;
    }

    public int getQuantidadeItensVendidos() {
        return quantidadeItensVendidos;
    }

    public void setQuantidadeItensVendidos(int quantidadeItensVendidos) {
        this.quantidadeItensVendidos = quantidadeItensVendidos;
    }

    public double getFaturamentoTotal() {
        return faturamentoTotal;
    }

    public void setFaturamentoTotal(double faturamentoTotal) {
        this.faturamentoTotal = faturamentoTotal;
    }

    public double getTicketMedio() {
        return ticketMedio;
    }

    public void setTicketMedio(double ticketMedio) {
        this.ticketMedio = ticketMedio;
    }

    public String getProdutoMaisVendido() {
        return produtoMaisVendido;
    }

    public void setProdutoMaisVendido(String produtoMaisVendido) {
        this.produtoMaisVendido = produtoMaisVendido;
    }

    public List<Venda> getVendas() {
        return vendas;
    }

    public void setVendas(List<Venda> vendas) {
        this.vendas = vendas;
    }
}
