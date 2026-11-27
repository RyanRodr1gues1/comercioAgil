package comercioagil.servicos;

import comercioagil.dtos.NotificacaoRequestDTO;
import comercioagil.dtos.NotificacaoResponseDTO;
import comercioagil.enums.CanalNotificacao;
import comercioagil.enums.StatusNotificacao;
import comercioagil.modelos.Alerta;
import comercioagil.modelos.Notificacao;
import comercioagil.modelos.Usuario;
import comercioagil.repositorio.AlertaRepository;
import comercioagil.repositorio.NotificacaoRepository;
import comercioagil.repositorio.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
        Usuario proprietario = usuarioRepository.findById(dto.idProprietario())
                .orElseThrow(() -> new IllegalArgumentException("Proprietário não encontrado."));

        Notificacao notificacao = new Notificacao();
        notificacao.setDestinatario(proprietario);
        notificacao.setTitulo(dto.titulo());
        notificacao.setMensagem(dto.mensagem());
        notificacao.setCanal(dto.canal());
        notificacao.setStatus(StatusNotificacao.ENVIADA);

        if (dto.idAlerta() != null) {
            Alerta alerta = alertaRepository.findById(dto.idAlerta())
                    .orElseThrow(() -> new IllegalArgumentException("Alerta não encontrado."));
            notificacao.setAlerta(alerta);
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
        return notificacaoRepository
                .findByDestinatarioIdUsuarioOrderByDataCriacaoDesc(idProprietario)
                .stream()
                .map(NotificacaoResponseDTO::fromEntity)
                .toList();
    }

    public List<NotificacaoResponseDTO> listarNaoLidas(Long idProprietario) {
        return notificacaoRepository
                .findByDestinatarioIdUsuarioAndStatusOrderByDataCriacaoDesc(
                        idProprietario, StatusNotificacao.ENVIADA)
                .stream()
                .map(NotificacaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public void marcarComoLida(Long idNotificacao) {
        Notificacao notificacao = notificacaoRepository.findById(idNotificacao)
                .orElseThrow(() -> new IllegalArgumentException("Notificação não encontrada."));
        notificacao.marcarComoLida();
        notificacaoRepository.save(notificacao);
    }
}
