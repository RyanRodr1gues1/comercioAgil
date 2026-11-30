package comercioagil.servicos;

import comercioagil.modelos.Alerta;
import comercioagil.modelos.Produtos;
import comercioagil.modelos.Usuario;
import comercioagil.repositorio.AlertaRepository;
import comercioagil.repositorio.ProdutosRepository;
import comercioagil.repositorio.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProdutosService {

    private final ProdutosRepository produtosRepository;
    private final AlertaRepository alertaRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacaoService notificacaoService;

    public ProdutosService(ProdutosRepository produtosRepository,
                           AlertaRepository alertaRepository,
                           UsuarioRepository usuarioRepository,
                           NotificacaoService notificacaoService) {
        this.produtosRepository = produtosRepository;
        this.alertaRepository = alertaRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacaoService = notificacaoService;
    }

    @Transactional
    public Produtos salvar(Produtos produto) {
        if (produto.getNome() == null || produto.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do produto é obrigatório.");
        }
        if (produto.getPreco() < 0) {
            throw new IllegalArgumentException("O preço não pode ser negativo.");
        }
        if (produto.getQuantidade() < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }

        Produtos salvo = produtosRepository.save(produto);
        verificarEstoqueBaixo(salvo);
        return salvo;
    }

    public List<Produtos> listarTodos() {
        return produtosRepository.findAll();
    }

    public Produtos buscarPorId(Long id) {
        Optional<Produtos> optional = produtosRepository.findById(id);
        if (!optional.isPresent()) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        return optional.get();
    }

    public List<Produtos> buscarPorNome(String nome) {
        return produtosRepository.findByNomeContainingIgnoreCase(nome);
    }

    public List<Produtos> listarComEstoqueBaixo() {
        List<Produtos> todos = produtosRepository.findAll();
        List<Produtos> comEstoqueBaixo = new ArrayList<>();

        for (int i = 0; i < todos.size(); i++) {
            Produtos p = todos.get(i);
            if (p.isEstoqueBaixo()) {
                comEstoqueBaixo.add(p);
            }
        }
        return comEstoqueBaixo;
    }

    @Transactional
    public Produtos atualizar(Long id, Produtos dadosAtualizados) {
        Produtos existente = buscarPorId(id);
        existente.setNome(dadosAtualizados.getNome());
        existente.setCategoria(dadosAtualizados.getCategoria());
        existente.setQuantidade(dadosAtualizados.getQuantidade());
        existente.setEstoqueMinimo(dadosAtualizados.getEstoqueMinimo());
        existente.setTamanho(dadosAtualizados.getTamanho());
        existente.setDescricao(dadosAtualizados.getDescricao());
        existente.setCor(dadosAtualizados.getCor());
        existente.setPreco(dadosAtualizados.getPreco());

        Produtos salvo = produtosRepository.save(existente);
        verificarEstoqueBaixo(salvo);
        return salvo;
    }

    @Transactional
    public void deletar(Long id) {
        Produtos produto = buscarPorId(id);
        produtosRepository.delete(produto);
    }

    public void verificarEstoqueBaixo(Produtos produto) {
        if (produto.isEstoqueBaixo()) {
            Alerta alerta = new Alerta();
            alerta.setTipoAlerta("REPOSICAO");
            alerta.setResultado("Produto '" + produto.getNome() + "' está com "
                    + produto.getQuantidade() + " un. (mínimo: " + produto.getEstoqueMinimo() + " un.).");
            alerta = alertaRepository.save(alerta);

            Optional<Usuario> proprietarioOpt = usuarioRepository.findById(1L);
            if (proprietarioOpt.isPresent()) {
                notificacaoService.notificarProprietarioSobreAlerta(proprietarioOpt.get(), alerta);
            }
        }
    }
}
