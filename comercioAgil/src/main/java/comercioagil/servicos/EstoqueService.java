package comercioagil.servicos;

import comercioagil.modelos.Estoque;
import comercioagil.modelos.Produtos;
import comercioagil.modelos.Usuario;
import comercioagil.repositorio.EstoqueRepository;
import comercioagil.repositorio.ProdutosRepository;
import comercioagil.repositorio.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EstoqueService {

    private final EstoqueRepository estoqueRepository;
    private final ProdutosRepository produtosRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProdutosService produtosService;

    public EstoqueService(EstoqueRepository estoqueRepository,
                          ProdutosRepository produtosRepository,
                          UsuarioRepository usuarioRepository,
                          ProdutosService produtosService) {
        this.estoqueRepository = estoqueRepository;
        this.produtosRepository = produtosRepository;
        this.usuarioRepository = usuarioRepository;
        this.produtosService = produtosService;
    }

    @Transactional
    public Estoque registrarEntrada(Long idProduto, Long idUsuario, int quantidade, String motivo) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade de entrada deve ser maior que zero.");
        }

        Produtos produto = buscarProduto(idProduto);
        Usuario usuario = buscarUsuarioOpcional(idUsuario);

        int saldoAnterior = produto.getQuantidade();
        int saldoAtual = saldoAnterior + quantidade;

        produto.setQuantidade(saldoAtual);
        produtosRepository.save(produto);

        Estoque movimentacao = new Estoque(
                produto,
                usuario,
                "ENTRADA",
                quantidade,
                saldoAnterior,
                saldoAtual,
                motivo
        );

        return estoqueRepository.save(movimentacao);
    }

    @Transactional
    public Estoque registrarSaida(Long idProduto, Long idUsuario, int quantidade, String motivo) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade de saída deve ser maior que zero.");
        }

        Produtos produto = buscarProduto(idProduto);
        if (quantidade > produto.getQuantidade()) {
            throw new IllegalArgumentException("Estoque insuficiente para o produto: " + produto.getNome());
        }

        Usuario usuario = buscarUsuarioOpcional(idUsuario);

        int saldoAnterior = produto.getQuantidade();
        int saldoAtual = saldoAnterior - quantidade;

        produto.setQuantidade(saldoAtual);
        produtosRepository.save(produto);

        // Dispara alerta automático se o saldo atingir o estoque mínimo
        produtosService.verificarEstoqueBaixo(produto);

        Estoque movimentacao = new Estoque(
                produto,
                usuario,
                "SAIDA",
                quantidade,
                saldoAnterior,
                saldoAtual,
                motivo
        );

        return estoqueRepository.save(movimentacao);
    }

    public List<Estoque> listarTodasMovimentacoes() {
        return estoqueRepository.findAll();
    }

    public List<Estoque> listarPorProduto(Long idProduto) {
        return estoqueRepository.findByProdutoIdOrderByDataMovimentacaoDesc(idProduto);
    }

    private Produtos buscarProduto(Long idProduto) {
        Optional<Produtos> opt = produtosRepository.findById(idProduto);
        if (!opt.isPresent()) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        return opt.get();
    }

    private Usuario buscarUsuarioOpcional(Long idUsuario) {
        if (idUsuario == null) {
            return null;
        }
        Optional<Usuario> opt = usuarioRepository.findById(idUsuario);
        if (opt.isPresent()) {
            return opt.get();
        }
        return null;
    }
}
