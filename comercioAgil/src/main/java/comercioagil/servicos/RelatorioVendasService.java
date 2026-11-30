package comercioagil.servicos;

import comercioagil.modelos.ItemVenda;
import comercioagil.modelos.RelatorioVendas;
import comercioagil.modelos.Venda;
import comercioagil.repositorio.VendaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class RelatorioVendasService {

    private final VendaRepository vendaRepository;

    public RelatorioVendasService(VendaRepository vendaRepository) {
        this.vendaRepository = vendaRepository;
    }

    public RelatorioVendas gerarRelatorioGeral() {
        LocalDate inicio = LocalDate.of(2000, 1, 1);
        LocalDate fim = LocalDate.now().plusDays(1);
        return gerarRelatorioPorPeriodo(inicio, fim);
    }

    public RelatorioVendas gerarRelatorioPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null) {
            throw new IllegalArgumentException("As datas de início e fim são obrigatórias.");
        }
        if (dataFim.isBefore(dataInicio)) {
            throw new IllegalArgumentException("A data final não pode ser anterior à data inicial.");
        }

        List<Venda> todasVendas = vendaRepository.findAll();
        RelatorioVendas relatorio = new RelatorioVendas(dataInicio, dataFim);

        int concluidas = 0;
        int canceladas = 0;
        int totalItens = 0;
        double faturamento = 0.0;
        List<Venda> vendasFiltradas = new ArrayList<>();

        // Listas paralelas simples para descobrir o produto mais vendido
        List<String> nomesProdutos = new ArrayList<>();
        List<Integer> quantidadesProdutos = new ArrayList<>();

        for (int i = 0; i < todasVendas.size(); i++) {
            Venda venda = todasVendas.get(i);
            LocalDate dataDaVenda = venda.getDataVenda().toLocalDate();

            boolean dentroDoPeriodo = !dataDaVenda.isBefore(dataInicio) && !dataDaVenda.isAfter(dataFim);

            if (dentroDoPeriodo) {
                vendasFiltradas.add(venda);

                if ("CANCELADA".equalsIgnoreCase(venda.getStatusVenda())) {
                    canceladas++;
                } else {
                    concluidas++;
                    faturamento = faturamento + venda.getValorTotal();

                    for (int j = 0; j < venda.getItens().size(); j++) {
                        ItemVenda item = venda.getItens().get(j);
                        totalItens = totalItens + item.getQuantidade();

                        String nomeProd = item.getProduto().getNome();
                        int indice = nomesProdutos.indexOf(nomeProd);
                        if (indice == -1) {
                            nomesProdutos.add(nomeProd);
                            quantidadesProdutos.add(item.getQuantidade());
                        } else {
                            int qtdAtual = quantidadesProdutos.get(indice);
                            quantidadesProdutos.set(indice, qtdAtual + item.getQuantidade());
                        }
                    }
                }
            }
        }

        String maisVendido = "Nenhum";
        int maiorQtd = 0;
        for (int i = 0; i < nomesProdutos.size(); i++) {
            if (quantidadesProdutos.get(i) > maiorQtd) {
                maiorQtd = quantidadesProdutos.get(i);
                maisVendido = nomesProdutos.get(i) + " (" + maiorQtd + " un.)";
            }
        }

        relatorio.setTotalVendasConcluidas(concluidas);
        relatorio.setTotalVendasCanceladas(canceladas);
        relatorio.setQuantidadeItensVendidos(totalItens);
        relatorio.setFaturamentoTotal(faturamento);
        relatorio.setProdutoMaisVendido(maisVendido);
        relatorio.setVendas(vendasFiltradas);
        relatorio.calcularTicketMedio();

        return relatorio;
    }
}
