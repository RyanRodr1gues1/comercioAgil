package comercioagil.controle;

import comercioagil.dtos.NotificacaoRequestDTO;
import comercioagil.dtos.NotificacaoResponseDTO;
import comercioagil.servicos.NotificacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notificacoes")
@CrossOrigin(origins = "*")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @PostMapping
    public ResponseEntity<NotificacaoResponseDTO> criar(
            @RequestBody @Valid NotificacaoRequestDTO dto) {
        NotificacaoResponseDTO response = notificacaoService.enviarNotificacao(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/proprietario/{idProprietario}")
    public ResponseEntity<List<NotificacaoResponseDTO>> listarTodas(
            @PathVariable Long idProprietario) {
        return ResponseEntity.ok(notificacaoService.listarTodas(idProprietario));
    }

    @GetMapping("/proprietario/{idProprietario}/nao-lidas")
    public ResponseEntity<List<NotificacaoResponseDTO>> listarNaoLidas(
            @PathVariable Long idProprietario) {
        return ResponseEntity.ok(notificacaoService.listarNaoLidas(idProprietario));
    }

    @PatchMapping("/{id}/lida")
    public ResponseEntity<Void> marcarComoLida(@PathVariable Long id) {
        notificacaoService.marcarComoLida(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> tratarErro(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erro", ex.getMessage()));
    }
}
