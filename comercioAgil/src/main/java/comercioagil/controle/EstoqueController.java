package comercioagil.controle;

import comercioagil.modelos.Estoque;
import comercioagil.servicos.EstoqueService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/estoque")
@CrossOrigin(origins = "*")
public class EstoqueController {

    private final EstoqueService estoqueService;

    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @PostMapping("/entrada")
    public ResponseEntity<Estoque> registrarEntrada(@RequestParam Long idProduto,
                                                    @RequestParam(required = false) Long idUsuario,
                                                    @RequestParam int quantidade,
                                                    @RequestParam(defaultValue = "Entrada de estoque") String motivo) {
        Estoque mov = estoqueService.registrarEntrada(idProduto, idUsuario, quantidade, motivo);
        return ResponseEntity.status(HttpStatus.CREATED).body(mov);
    }

    @PostMapping("/saida")
    public ResponseEntity<Estoque> registrarSaida(@RequestParam Long idProduto,
                                                  @RequestParam(required = false) Long idUsuario,
                                                  @RequestParam int quantidade,
                                                  @RequestParam(defaultValue = "Saída manual de estoque") String motivo) {
        Estoque mov = estoqueService.registrarSaida(idProduto, idUsuario, quantidade, motivo);
        return ResponseEntity.status(HttpStatus.CREATED).body(mov);
    }

    @GetMapping
    public ResponseEntity<List<Estoque>> listarTodas() {
        return ResponseEntity.ok(estoqueService.listarTodasMovimentacoes());
    }

    @GetMapping("/produto/{idProduto}")
    public ResponseEntity<List<Estoque>> listarPorProduto(@PathVariable Long idProduto) {
        return ResponseEntity.ok(estoqueService.listarPorProduto(idProduto));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> tratarErro(IllegalArgumentException ex) {
        Map<String, String> erro = new HashMap<>();
        erro.put("erro", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }
}
