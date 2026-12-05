package comercioagil.servicos;

import comercioagil.excecoes.RecursoNaoEncontradoException;
import comercioagil.excecoes.RegraNegocioException;
import comercioagil.modelos.Envio;
import comercioagil.modelos.ItemVenda;
import comercioagil.modelos.Produtos;
import comercioagil.modelos.Usuario;
import comercioagil.modelos.Venda;
import comercioagil.repositorio.EnvioRepository;
import comercioagil.repositorio.ProdutosRepository;
import comercioagil.repositorio.UsuarioRepository;
import comercioagil.repositorio.VendaRepository;
import comercioagil.util.ValidadorDados;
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
    private final EnvioRepository envioRepository;
    private final EstoqueService estoqueService;

    public VendaService(VendaRepository vendaRepository,
                        ProdutosRepository produtosRepository,
                        UsuarioRepository usuarioRepository,
                        EnvioRepository envioRepository,
                        EstoqueService estoqueService) {
        this.vendaRepository = vendaRepository;
        this.produtosRepository = produtosRepository;
        this.usuarioRepository = usuarioRepository;
        this.envioRepository = envioRepository;
        this.estoqueService = estoqueService;
    }

    @Transactional
    public Venda registrarVenda(Venda venda) {
        if (venda == null) {
            throw new RegraNegocioException("Os dados da venda são obrigatórios.");
        }
        if (venda.getItens() == null || venda.getItens().isEmpty()) {
            throw new RegraNegocioException("A venda deve conter pelo menos um item.");
        }

        if (venda.getFormaPagamento() == null || venda.getFormaPagamento().trim().isEmpty()) {
            throw new RegraNegocioException("A forma de pagamento é obrigatória.");
        }
        String formaPgto = venda.getFormaPagamento().trim().toUpperCase();
        if (!formaPgto.equals("PIX") && !formaPgto.equals("CARTAO_CREDITO")
                && !formaPgto.equals("CARTAO_DEBITO") && !formaPgto.equals("DINHEIRO")) {
            throw new RegraNegocioException("Forma de pagamento inválida. Use: PIX, CARTAO_CREDITO, CARTAO_DEBITO ou DINHEIRO.");
        }
        venda.setFormaPagamento(formaPgto);

        if (venda.getCpfCliente() != null && !venda.getCpfCliente().trim().isEmpty()) {
            if (!ValidadorDados.isCpfValido(venda.getCpfCliente())) {
                throw new RegraNegocioException("CPF do cliente inválido.");
            }
            venda.setCpfCliente(ValidadorDados.formatarCpf(venda.getCpfCliente()));
        }

        Long idUsuario = null;
        if (venda.getUsuario() != null && venda.getUsuario().getIdUsuario() != null) {
            idUsuario = venda.getUsuario().getIdUsuario();
            Optional<Usuario> usuarioOpt = usuarioRepository.findById(idUsuario);
            if (!usuarioOpt.isPresent()) {
                throw new RecursoNaoEncontradoException("Usuário vendedor não encontrado para o ID " + idUsuario + ".");
            }
            venda.setUsuario(usuarioOpt.get());
        }

        if (venda.getNomeCliente() == null || venda.getNomeCliente().trim().isEmpty()) {
            venda.setNomeCliente("Cliente Balcão");
        } else {
            venda.setNomeCliente(venda.getNomeCliente().trim());
        }

        venda.setDataVenda(LocalDateTime.now());
        venda.setStatusVenda("CONCLUIDA");

        for (int i = 0; i < venda.getItens().size(); i++) {
            ItemVenda item = venda.getItens().get(i);

            if (item.getProduto() == null || item.getProduto().getId() == null) {
                throw new RegraNegocioException("Produto não informado no item " + (i + 1) + " da venda.");
            }

            Optional<Produtos> prodOpt = produtosRepository.findById(item.getProduto().getId());
            if (!prodOpt.isPresent()) {
                throw new RecursoNaoEncontradoException("Produto não encontrado para o ID " + item.getProduto().getId() + ".");
            }

            Produtos produto = prodOpt.get();
            if (item.getQuantidade() <= 0) {
                throw new RegraNegocioException("A quantidade vendida deve ser maior que zero para o produto: " + produto.getNome());
            }

            estoqueService.registrarSaida(
                    produto.getId(),
                    idUsuario,
                    item.getQuantidade(),
                    "Venda para cliente " + venda.getNomeCliente()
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
        if (id == null) {
            throw new RegraNegocioException("O ID da venda é obrigatório.");
        }
        Optional<Venda> opt = vendaRepository.findById(id);
        if (!opt.isPresent()) {
            throw new RecursoNaoEncontradoException("Venda não encontrada para o ID " + id + ".");
        }
        return opt.get();
    }

    @Transactional
    public Venda cancelarVenda(Long idVenda) {
        Venda venda = buscarPorId(idVenda);

        if ("CANCELADA".equalsIgnoreCase(venda.getStatusVenda())) {
            throw new RegraNegocioException("Esta venda já está cancelada.");
        }

        List<Envio> enviosDaVenda = envioRepository.findByVendaIdVenda(idVenda);
        for (int i = 0; i < enviosDaVenda.size(); i++) {
            Envio envio = enviosDaVenda.get(i);
            if ("ENVIADO".equalsIgnoreCase(envio.getStatusEnvio()) || "ENTREGUE".equalsIgnoreCase(envio.getStatusEnvio())) {
                throw new RegraNegocioException("Não é possível cancelar esta venda pois o envio #" + envio.getIdEnvio() + " já foi despachado.");
            }
            if ("PREPARANDO".equalsIgnoreCase(envio.getStatusEnvio())) {
                envio.cancelar();
                envioRepository.save(envio);
            }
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
