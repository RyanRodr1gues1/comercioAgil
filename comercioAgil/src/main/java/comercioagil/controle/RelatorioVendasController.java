package comercioagil.controle;

import comercioagil.modelos.RelatorioVendas;
import comercioagil.servicos.RelatorioVendasService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/relatorios/vendas")
@CrossOrigin(origins = "*")
public class RelatorioVendasController {

    private final RelatorioVendasService relatorioVendasService;

    public RelatorioVendasController(RelatorioVendasService relatorioVendasService) {
        this.relatorioVendasService = relatorioVendasService;
    }

    @GetMapping
    public ResponseEntity<RelatorioVendas> gerarRelatorioGeral() {
        return ResponseEntity.ok(relatorioVendasService.gerarRelatorioGeral());
    }

    @GetMapping("/periodo")
    public ResponseEntity<RelatorioVendas> gerarRelatorioPorPeriodo(@RequestParam String inicio,
                                                                    @RequestParam String fim) {
        LocalDate dataInicio = LocalDate.parse(inicio);
        LocalDate dataFim = LocalDate.parse(fim);
        return ResponseEntity.ok(relatorioVendasService.gerarRelatorioPorPeriodo(dataInicio, dataFim));
    }
}
