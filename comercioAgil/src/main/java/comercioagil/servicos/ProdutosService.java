package comercioagil.servicos;

import comercioagil.excecoes.DadosDuplicadosException;
import comercioagil.excecoes.RecursoNaoEncontradoException;
import comercioagil.excecoes.RegraNegocioException;
import comercioagil.modelos.Alerta;
import comercioagil.modelos.Estoque;
import comercioagil.modelos.Produtos;
import comercioagil.modelos.Usuario;
import comercioagil.repositorio.AlertaRepository;
import comercioagil.repositorio.EstoqueRepository;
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
    private final EstoqueRepository estoqueRepository;
    private final AlertaRepository alertaRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacaoService notificacaoService;

    public ProdutosService(ProdutosRepository produtosRepository,
                           EstoqueRepository estoqueRepository,
                           AlertaRepository alertaRepository,
                           UsuarioRepository usuarioRepository,
                           NotificacaoService notificacaoService) {
        this.produtosRepository = produtosRepository;
        this.estoqueRepository = estoqueRepository;
        this.alertaRepository = alertaRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacaoService = notificacaoService;
    }

    @Transactional
    public Produtos salvar(Produtos produto) {
        validarCamposProduto(produto);

        String nomeLimpo = produto.getNome().trim();
        if (produtosRepository.findByNomeIgnoreCase(nomeLimpo) != null) {
            throw new DadosDuplicadosException("Já existe um produto cadastrado com o nome '" + nomeLimpo + "'.");
        }

        produto.setNome(nomeLimpo);
        Produtos salvo = produtosRepository.save(produto);
        verificarEstoqueBaixo(salvo);
        return salvo;
    }

    public List<Produtos> listarTodos() {
        return produtosRepository.findAll();
    }

    public Produtos buscarPorId(Long id) {
        if (id == null) {
            throw new RegraNegocioException("O ID do produto é obrigatório.");
        }
        Optional<Produtos> optional = produtosRepository.findById(id);
        if (!optional.isPresent()) {
            throw new RecursoNaoEncontradoException("Produto não encontrado para o ID " + id + ".");
        }
        return optional.get();
    }

    public List<Produtos> buscarPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new RegraNegocioException("Informe um termo para pesquisar o produto.");
        }
        return produtosRepository.findByNomeContainingIgnoreCase(nome.trim());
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
        validarCamposProduto(dadosAtualizados);

        String nomeLimpo = dadosAtualizados.getNome().trim();
        Produtos outroProduto = produtosRepository.findByNomeIgnoreCase(nomeLimpo);
        if (outroProduto != null && !outroProduto.getId().equals(id)) {
            throw new DadosDuplicadosException("Já existe outro produto cadastrado com o nome '" + nomeLimpo + "'.");
        }

        existente.setNome(nomeLimpo);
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

        List<Estoque> historico = estoqueRepository.findByProdutoIdOrderByDataMovimentacaoDesc(id);
        if (historico != null && !historico.isEmpty()) {
            throw new RegraNegocioException("Não é possível excluir um produto que já possui movimentações de estoque ou vendas.");
        }

        produtosRepository.delete(produto);
    }

    private void validarCamposProduto(Produtos produto) {
        if (produto == null) {
            throw new RegraNegocioException("Os dados do produto são obrigatórios.");
        }
        if (produto.getNome() == null || produto.getNome().trim().length() < 2) {
            throw new RegraNegocioException("O nome do produto é obrigatório e deve ter pelo menos 2 caracteres.");
        }
        if (produto.getPreco() <= 0) {
            throw new RegraNegocioException("O preço de venda deve ser maior que zero.");
        }
        if (produto.getQuantidade() < 0) {
            throw new RegraNegocioException("A quantidade em estoque não pode ser negativa.");
        }
        if (produto.getEstoqueMinimo() < 0) {
            throw new RegraNegocioException("O estoque mínimo não pode ser negativo.");
        }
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
