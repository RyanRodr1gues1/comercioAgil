package comercioagil.servicos;

import comercioagil.modelos.ItemVenda;
import comercioagil.modelos.Produtos;
import comercioagil.modelos.Usuario;
import comercioagil.modelos.Venda;
import comercioagil.repositorio.ProdutosRepository;
import comercioagil.repositorio.UsuarioRepository;
import comercioagil.repositorio.VendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ProdutosRepository produtosRepository;
    private final UsuarioRepository usuarioRepository;
    private final EstoqueService estoqueService;

    public VendaService(VendaRepository vendaRepository,
                        ProdutosRepository produtosRepository,
                        UsuarioRepository usuarioRepository,
                        EstoqueService estoqueService) {
        this.vendaRepository = vendaRepository;
        this.produtosRepository = produtosRepository;
        this.usuarioRepository = usuarioRepository;
        this.estoqueService = estoqueService;
    }

    @Transactional
    public Venda registrarVenda(Venda venda) {
        if (venda.getItens() == null || venda.getItens().isEmpty()) {
            throw new IllegalArgumentException("A venda deve conter pelo menos um item.");
        }

        Long idUsuario = null;
        if (venda.getUsuario() != null && venda.getUsuario().getIdUsuario() != null) {
            idUsuario = venda.getUsuario().getIdUsuario();
            Optional<Usuario> usuarioOpt = usuarioRepository.findById(idUsuario);
            if (!usuarioOpt.isPresent()) {
                throw new IllegalArgumentException("Usuário vendedor não encontrado.");
            }
            venda.setUsuario(usuarioOpt.get());
        }

        venda.setDataVenda(LocalDateTime.now());
        venda.setStatusVenda("CONCLUIDA");

        for (int i = 0; i < venda.getItens().size(); i++) {
            ItemVenda item = venda.getItens().get(i);

            if (item.getProduto() == null || item.getProduto().getId() == null) {
                throw new IllegalArgumentException("Produto não informado no item da venda.");
            }

            Optional<Produtos> prodOpt = produtosRepository.findById(item.getProduto().getId());
            if (!prodOpt.isPresent()) {
                throw new IllegalArgumentException("Produto não encontrado: ID " + item.getProduto().getId());
            }

            Produtos produto = prodOpt.get();
            if (item.getQuantidade() <= 0) {
                throw new IllegalArgumentException("Quantidade inválida para o produto: " + produto.getNome());
            }

            // Dá baixa no estoque e registra a movimentação
            estoqueService.registrarSaida(
                    produto.getId(),
                    idUsuario,
                    item.getQuantidade(),
                    "Venda para cliente " + (venda.getNomeCliente() != null ? venda.getNomeCliente() : "Balcão")
            );

            item.setProduto(produto);
            item.setPrecoUnitario(produto.getPreco());
            item.calcularSubtotal();
            item.setVenda(venda);
        }

        venda.calcularValorTotal();
        return vendaRepository.save(venda);
    }

    public List<Venda> listarTodas() {
        return vendaRepository.findAll();
    }

    public Venda buscarPorId(Long id) {
        Optional<Venda> opt = vendaRepository.findById(id);
        if (!opt.isPresent()) {
            throw new IllegalArgumentException("Venda não encontrada.");
        }
        return opt.get();
    }

    @Transactional
    public Venda cancelarVenda(Long idVenda) {
        Venda venda = buscarPorId(idVenda);

        if ("CANCELADA".equalsIgnoreCase(venda.getStatusVenda())) {
            throw new IllegalArgumentException("Esta venda já está cancelada.");
        }

        Long idUsuario = null;
        if (venda.getUsuario() != null) {
            idUsuario = venda.getUsuario().getIdUsuario();
        }

        for (int i = 0; i < venda.getItens().size(); i++) {
            ItemVenda item = venda.getItens().get(i);
            estoqueService.registrarEntrada(
                    item.getProduto().getId(),
                    idUsuario,
                    item.getQuantidade(),
                    "Estorno por cancelamento da venda #" + venda.getIdVenda()
            );
        }

        venda.setStatusVenda("CANCELADA");
        return vendaRepository.save(venda);
    }
}
