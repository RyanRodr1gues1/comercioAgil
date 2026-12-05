package comercioagil;

import comercioagil.modelos.Alerta;
import comercioagil.modelos.Usuario;
import comercioagil.repositorio.AlertaRepository;
import comercioagil.repositorio.UsuarioRepository;
import comercioagil.servicos.NotificacaoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ComercioAgilApplication {

    public static void main(String[] args) {
        SpringApplication.run(ComercioAgilApplication.class, args);
    }

    @Bean
    CommandLineRunner inicializarDadosTeste(UsuarioRepository usuarioRepository,
                                            AlertaRepository alertaRepository,
                                            NotificacaoService notificacaoService) {
        return args -> {
            if (usuarioRepository.count() == 0) {
                Usuario proprietario = new Usuario();
                proprietario.setNomeCompleto("Proprietário Comércio Ágil");
                proprietario.setCpf("529.982.247-25");
                proprietario.setEmail("proprietario@comercioagil.com");
                proprietario.setLogin("admin");
                proprietario.setSenha("admin123");
                proprietario.setPerfil("PROPRIETARIO");
                proprietario = usuarioRepository.save(proprietario);

                Alerta alerta = new Alerta();
                alerta.setTipoAlerta("REPOSICAO");
                alerta.setResultado("Estoque atual (2 un.) atingiu o mínimo (5 un.). Sugestão de compra: 15 unidades.");
                alerta = alertaRepository.save(alerta);

                notificacaoService.notificarProprietarioSobreAlerta(proprietario, alerta);

                System.out.println("======================================================");
                System.out.println(" API PRONTA! Abra no navegador: http://localhost:8080 ");
                System.out.println(" Login inicial: admin | Senha inicial: admin123       ");
                System.out.println(" Console H2: http://localhost:8080/h2-console         ");
                System.out.println("======================================================");
            }
        };
    }
}
