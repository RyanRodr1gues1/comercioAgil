package comercioagil.servicos;

import comercioagil.excecoes.DadosDuplicadosException;
import comercioagil.excecoes.RecursoNaoEncontradoException;
import comercioagil.excecoes.RegraNegocioException;
import comercioagil.modelos.Envio;
import comercioagil.modelos.Venda;
import comercioagil.repositorio.EnvioRepository;
import comercioagil.repositorio.VendaRepository;
import comercioagil.util.ValidadorDados;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EnvioService {

    private final EnvioRepository envioRepository;
    private final VendaRepository vendaRepository;

    public EnvioService(EnvioRepository envioRepository, VendaRepository vendaRepository) {
        this.envioRepository = envioRepository;
        this.vendaRepository = vendaRepository;
    }

    @Transactional
    public Envio criarEnvio(Envio envio) {
        if (envio == null || envio.getVenda() == null || envio.getVenda().getIdVenda() == null) {
            throw new RegraNegocioException("O ID da venda é obrigatório para criar o envio.");
        }

        Long idVenda = envio.getVenda().getIdVenda();
        Optional<Venda> vendaOpt = vendaRepository.findById(idVenda);
        if (!vendaOpt.isPresent()) {
            throw new RecursoNaoEncontradoException("Venda não encontrada para o ID " + idVenda + ".");
        }

        Venda venda = vendaOpt.get();
        if ("CANCELADA".equalsIgnoreCase(venda.getStatusVenda())) {
            throw new RegraNegocioException("Não é possível criar envio para uma venda cancelada.");
        }

        List<Envio> enviosExistentes = envioRepository.findByVendaIdVenda(idVenda);
        for (int i = 0; i < enviosExistentes.size(); i++) {
            Envio existente = enviosExistentes.get(i);
            if (!"CANCELADO".equalsIgnoreCase(existente.getStatusEnvio())) {
                throw new DadosDuplicadosException("Já existe um envio ativo (#" + existente.getIdEnvio() + ") para esta venda.");
            }
        }

        if (envio.getEnderecoEntrega() == null || envio.getEnderecoEntrega().trim().length() < 5) {
            throw new RegraNegocioException("O endereço de entrega é obrigatório e deve ser completo.");
        }

        if (envio.getCep() != null && !envio.getCep().trim().isEmpty()) {
            if (!ValidadorDados.isCepValido(envio.getCep())) {
                throw new RegraNegocioException("CEP inválido. Informe 8 dígitos numéricos.");
            }
            envio.setCep(ValidadorDados.formatarCep(envio.getCep()));
        }

        if (envio.getValorFrete() < 0) {
            throw new RegraNegocioException("O valor do frete não pode ser negativo.");
        }

        if (envio.getDestinatario() == null || envio.getDestinatario().trim().isEmpty()) {
            envio.setDestinatario(venda.getNomeCliente() != null ? venda.getNomeCliente() : "Cliente");
        } else {
            envio.setDestinatario(envio.getDestinatario().trim());
        }

        envio.setEnderecoEntrega(envio.getEnderecoEntrega().trim());
        envio.setVenda(venda);
        envio.setStatusEnvio("PREPARANDO");

        return envioRepository.save(envio);
    }

    public List<Envio> listarTodos() {
        return envioRepository.findAll();
    }

    public Envio buscarPorId(Long id) {
        if (id == null) {
            throw new RegraNegocioException("O ID do envio é obrigatório.");
        }
        Optional<Envio> opt = envioRepository.findById(id);
        if (!opt.isPresent()) {
            throw new RecursoNaoEncontradoException("Envio não encontrado para o ID " + id + ".");
        }
        return opt.get();
    }

    public List<Envio> listarPorStatus(String status) {
        return envioRepository.findByStatusEnvioIgnoreCase(status);
    }

    public Envio buscarPorRastreio(String codigoRastreio) {
        if (codigoRastreio == null || codigoRastreio.trim().isEmpty()) {
            throw new RegraNegocioException("Informe o código de rastreio.");
        }
        Envio envio = envioRepository.findByCodigoRastreio(codigoRastreio.trim().toUpperCase());
        if (envio == null) {
            throw new RecursoNaoEncontradoException("Nenhum envio encontrado com o código de rastreio: " + codigoRastreio);
        }
        return envio;
    }

    @Transactional
    public Envio despacharEnvio(Long id, String codigoRastreio) {
        Envio envio = buscarPorId(id);

        if (!"PREPARANDO".equalsIgnoreCase(envio.getStatusEnvio())) {
            throw new RegraNegocioException("Apenas envios com status PREPARANDO podem ser despachados.");
        }

        if (codigoRastreio == null || codigoRastreio.trim().length() < 4) {
            throw new RegraNegocioException("O código de rastreio é obrigatório e deve ter pelo menos 4 caracteres.");
        }

        String codigoLimpo = codigoRastreio.trim().toUpperCase();
        Envio rastreioDuplicado = envioRepository.findByCodigoRastreio(codigoLimpo);
        if (rastreioDuplicado != null && !rastreioDuplicado.getIdEnvio().equals(id)) {
            throw new DadosDuplicadosException("Este código de rastreio já está vinculado a outro envio.");
        }

        envio.despachar(codigoLimpo);
        return envioRepository.save(envio);
    }

    @Transactional
    public Envio confirmarEntrega(Long id) {
        Envio envio = buscarPorId(id);

        if (!"ENVIADO".equalsIgnoreCase(envio.getStatusEnvio())) {
            throw new RegraNegocioException("Apenas envios com status ENVIADO podem ser marcados como entregues.");
        }

        envio.confirmarEntrega();
        return envioRepository.save(envio);
    }

    @Transactional
    public Envio cancelarEnvio(Long id) {
        Envio envio = buscarPorId(id);

        if ("ENTREGUE".equalsIgnoreCase(envio.getStatusEnvio())) {
            throw new RegraNegocioException("Não é possível cancelar um envio já entregue.");
        }
        if ("CANCELADO".equalsIgnoreCase(envio.getStatusEnvio())) {
            throw new RegraNegocioException("Este envio já está cancelado.");
        }

        envio.cancelar();
        return envioRepository.save(envio);
    }
}
