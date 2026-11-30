package comercioagil.controle;

import comercioagil.modelos.Produtos;
import comercioagil.servicos.ProdutosService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/produtos")
@CrossOrigin(origins = "*")
public class ProdutosController {

    private final ProdutosService produtosService;

    public ProdutosController(ProdutosService produtosService) {
        this.produtosService = produtosService;
    }

    @PostMapping
    public ResponseEntity<Produtos> criar(@RequestBody Produtos produto) {
        Produtos salvo = produtosService.salvar(produto);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @GetMapping
    public ResponseEntity<List<Produtos>> listarTodos() {
        return ResponseEntity.ok(produtosService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produtos> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(produtosService.buscarPorId(id));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Produtos>> buscarPorNome(@RequestParam String nome) {
        return ResponseEntity.ok(produtosService.buscarPorNome(nome));
    }

    @GetMapping("/estoque-baixo")
    public ResponseEntity<List<Produtos>> listarComEstoqueBaixo() {
        return ResponseEntity.ok(produtosService.listarComEstoqueBaixo());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Produtos> atualizar(@PathVariable Long id, @RequestBody Produtos produto) {
        return ResponseEntity.ok(produtosService.atualizar(id, produto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        produtosService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> tratarErro(IllegalArgumentException ex) {
        Map<String, String> erro = new HashMap<>();
        erro.put("erro", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }
}
