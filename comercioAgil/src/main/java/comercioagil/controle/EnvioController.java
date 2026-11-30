package comercioagil.controle;

import comercioagil.modelos.Envio;
import comercioagil.servicos.EnvioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/envios")
@CrossOrigin(origins = "*")
public class EnvioController {

    private final EnvioService envioService;

    public EnvioController(EnvioService envioService) {
        this.envioService = envioService;
    }

    @PostMapping
    public ResponseEntity<Envio> criarEnvio(@RequestBody Envio envio) {
        Envio salvo = envioService.criarEnvio(envio);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @GetMapping
    public ResponseEntity<List<Envio>> listarTodos() {
        return ResponseEntity.ok(envioService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Envio> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(envioService.buscarPorId(id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Envio>> listarPorStatus(@PathVariable String status) {
        return ResponseEntity.ok(envioService.listarPorStatus(status));
    }

    @GetMapping("/rastreio/{codigo}")
    public ResponseEntity<Envio> buscarPorRastreio(@PathVariable String codigo) {
        return ResponseEntity.ok(envioService.buscarPorRastreio(codigo));
    }

    @PatchMapping("/{id}/despachar")
    public ResponseEntity<Envio> despachar(@PathVariable Long id,
                                           @RequestParam String codigoRastreio) {
        return ResponseEntity.ok(envioService.despacharEnvio(id, codigoRastreio));
    }

    @PatchMapping("/{id}/entregar")
    public ResponseEntity<Envio> confirmarEntrega(@PathVariable Long id) {
        return ResponseEntity.ok(envioService.confirmarEntrega(id));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Envio> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(envioService.cancelarEnvio(id));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> tratarErro(IllegalArgumentException ex) {
        Map<String, String> erro = new HashMap<>();
        erro.put("erro", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }
}
