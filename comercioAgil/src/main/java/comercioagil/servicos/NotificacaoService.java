package comercioagil.servicos;

import comercioagil.dtos.NotificacaoRequestDTO;
import comercioagil.dtos.NotificacaoResponseDTO;
import comercioagil.enums.CanalNotificacao;
import comercioagil.enums.StatusNotificacao;
import comercioagil.excecoes.RecursoNaoEncontradoException;
import comercioagil.excecoes.RegraNegocioException;
import comercioagil.modelos.Alerta;
import comercioagil.modelos.Notificacao;
import comercioagil.modelos.Usuario;
import comercioagil.repositorio.AlertaRepository;
import comercioagil.repositorio.NotificacaoRepository;
import comercioagil.repositorio.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AlertaRepository alertaRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository,
                              UsuarioRepository usuarioRepository,
                              AlertaRepository alertaRepository) {
        this.notificacaoRepository = notificacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.alertaRepository = alertaRepository;
    }

    @Transactional
    public NotificacaoResponseDTO enviarNotificacao(NotificacaoRequestDTO dto) {
        if (dto == null || dto.getIdProprietario() == null) {
            throw new RegraNegocioException("O ID do proprietário destinatário é obrigatório.");
        }
        if (dto.getTitulo() == null || dto.getTitulo().trim().isEmpty()) {
            throw new RegraNegocioException("O título da notificação é obrigatório.");
        }
        if (dto.getMensagem() == null || dto.getMensagem().trim().isEmpty()) {
            throw new RegraNegocioException("A mensagem da notificação é obrigatória.");
        }
        if (dto.getCanal() == null) {
            throw new RegraNegocioException("O canal de envio da notificação é obrigatório.");
        }

        Optional<Usuario> propOpt = usuarioRepository.findById(dto.getIdProprietario());
        if (!propOpt.isPresent()) {
            throw new RecursoNaoEncontradoException("Proprietário não encontrado para o ID " + dto.getIdProprietario() + ".");
        }

        Notificacao notificacao = new Notificacao();
        notificacao.setDestinatario(propOpt.get());
        notificacao.setTitulo(dto.getTitulo().trim());
        notificacao.setMensagem(dto.getMensagem().trim());
        notificacao.setCanal(dto.getCanal());
        notificacao.setStatus(StatusNotificacao.ENVIADA);

        if (dto.getIdAlerta() != null) {
            Optional<Alerta> alertaOpt = alertaRepository.findById(dto.getIdAlerta());
            if (!alertaOpt.isPresent()) {
                throw new RecursoNaoEncontradoException("Alerta não encontrado para o ID " + dto.getIdAlerta() + ".");
            }
            notificacao.setAlerta(alertaOpt.get());
        }

        Notificacao salva = notificacaoRepository.save(notificacao);
        return NotificacaoResponseDTO.fromEntity(salva);
    }

    @Transactional
    public void notificarProprietarioSobreAlerta(Usuario proprietario, Alerta alerta) {
        Notificacao notificacao = new Notificacao();
        notificacao.setDestinatario(proprietario);
        notificacao.setAlerta(alerta);
        notificacao.setTitulo("Alerta Inteligente: " + alerta.getTipoAlerta());
        notificacao.setMensagem(alerta.getResultado());
        notificacao.setCanal(CanalNotificacao.SISTEMA);
        notificacao.setStatus(StatusNotificacao.ENVIADA);
        notificacaoRepository.save(notificacao);
    }

    public List<NotificacaoResponseDTO> listarTodas(Long idProprietario) {
        List<Notificacao> lista = notificacaoRepository
                .findByDestinatarioIdUsuarioOrderByDataCriacaoDesc(idProprietario);

        List<NotificacaoResponseDTO> resposta = new ArrayList<>();
        for (int i = 0; i < lista.size(); i++) {
            resposta.add(NotificacaoResponseDTO.fromEntity(lista.get(i)));
        }
        return resposta;
    }

    public List<NotificacaoResponseDTO> listarNaoLidas(Long idProprietario) {
        List<Notificacao> lista = notificacaoRepository
                .findByDestinatarioIdUsuarioAndStatusOrderByDataCriacaoDesc(
                        idProprietario, StatusNotificacao.ENVIADA);

        List<NotificacaoResponseDTO> resposta = new ArrayList<>();
        for (int i = 0; i < lista.size(); i++) {
            resposta.add(NotificacaoResponseDTO.fromEntity(lista.get(i)));
        }
        return resposta;
    }

    @Transactional
    public void marcarComoLida(Long idNotificacao) {
        Optional<Notificacao> opt = notificacaoRepository.findById(idNotificacao);
        if (!opt.isPresent()) {
            throw new RecursoNaoEncontradoException("Notificação não encontrada para o ID " + idNotificacao + ".");
        }
        Notificacao notificacao = opt.get();
        if (notificacao.getStatus() == StatusNotificacao.LIDA) {
            throw new RegraNegocioException("Esta notificação já está marcada como lida.");
        }
        notificacao.marcarComoLida();
        notificacaoRepository.save(notificacao);
    }
}
