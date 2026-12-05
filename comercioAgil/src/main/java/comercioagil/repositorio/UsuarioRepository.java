package comercioagil.repositorio;

import comercioagil.modelos.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Usuario findByEmailIgnoreCase(String email);
    Usuario findByLoginIgnoreCase(String login);
    Usuario findByCpf(String cpf);
    Usuario findBySenha(String senha);
}
