package comercioagil.servicos;

import comercioagil.modelos.Envio;
import comercioagil.modelos.Venda;
import comercioagil.repositorio.EnvioRepository;
import comercioagil.repositorio.VendaRepository;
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
        if (envio.getVenda() == null || envio.getVenda().getIdVenda() == null) {
            throw new IllegalArgumentException("O ID da venda é obrigatório para criar o envio.");
        }

        Optional<Venda> vendaOpt = vendaRepository.findById(envio.getVenda().getIdVenda());
        if (!vendaOpt.isPresent()) {
            throw new IllegalArgumentException("Venda não encontrada.");
        }

        Venda venda = vendaOpt.get();
        if ("CANCELADA".equalsIgnoreCase(venda.getStatusVenda())) {
            throw new IllegalArgumentException("Não é possível criar envio para uma venda cancelada.");
        }

        if (envio.getEnderecoEntrega() == null || envio.getEnderecoEntrega().trim().isEmpty()) {
            throw new IllegalArgumentException("O endereço de entrega é obrigatório.");
        }

        if (envio.getDestinatario() == null || envio.getDestinatario().trim().isEmpty()) {
            envio.setDestinatario(venda.getNomeCliente() != null ? venda.getNomeCliente() : "Cliente");
        }

        envio.setVenda(venda);
        envio.setStatusEnvio("PREPARANDO");

        return envioRepository.save(envio);
    }

    public List<Envio> listarTodos() {
        return envioRepository.findAll();
    }

    public Envio buscarPorId(Long id) {
        Optional<Envio> opt = envioRepository.findById(id);
        if (!opt.isPresent()) {
            throw new IllegalArgumentException("Envio não encontrado.");
        }
        return opt.get();
    }

    public List<Envio> listarPorStatus(String status) {
        return envioRepository.findByStatusEnvioIgnoreCase(status);
    }

    public Envio buscarPorRastreio(String codigoRastreio) {
        Envio envio = envioRepository.findByCodigoRastreio(codigoRastreio);
        if (envio == null) {
            throw new IllegalArgumentException("Nenhum envio encontrado com o código de rastreio informado.");
        }
        return envio;
    }

    @Transactional
    public Envio despacharEnvio(Long id, String codigoRastreio) {
        Envio envio = buscarPorId(id);

        if (!"PREPARANDO".equalsIgnoreCase(envio.getStatusEnvio())) {
            throw new IllegalArgumentException("Apenas envios com status PREPARANDO podem ser despachados.");
        }

        if (codigoRastreio == null || codigoRastreio.trim().isEmpty()) {
            throw new IllegalArgumentException("O código de rastreio é obrigatório para despachar.");
        }

        envio.despachar(codigoRastreio);
        return envioRepository.save(envio);
    }

    @Transactional
    public Envio confirmarEntrega(Long id) {
        Envio envio = buscarPorId(id);

        if (!"ENVIADO".equalsIgnoreCase(envio.getStatusEnvio())) {
            throw new IllegalArgumentException("Apenas envios com status ENVIADO podem ser marcados como entregues.");
        }

        envio.confirmarEntrega();
        return envioRepository.save(envio);
    }

    @Transactional
    public Envio cancelarEnvio(Long id) {
        Envio envio = buscarPorId(id);

        if ("ENTREGUE".equalsIgnoreCase(envio.getStatusEnvio())) {
            throw new IllegalArgumentException("Não é possível cancelar um envio já entregue.");
        }

        envio.cancelar();
        return envioRepository.save(envio);
    }
}
