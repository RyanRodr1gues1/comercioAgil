package comercioagil.servicos;

import comercioagil.modelos.Usuario;
import comercioagil.repositorio.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Usuario cadastrar(Usuario usuario) {
        if (usuario.getNomeCompleto() == null || usuario.getNomeCompleto().trim().isEmpty()) {
            throw new IllegalArgumentException("O nome completo do usuário é obrigatório.");
        }
        if (usuario.getEmail() == null || usuario.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("O e-mail do usuário é obrigatório.");
        }

        Usuario existenteEmail = usuarioRepository.findByEmail(usuario.getEmail());
        if (existenteEmail != null) {
            throw new IllegalArgumentException("Já existe um usuário cadastrado com este e-mail.");
        }

        if (usuario.getPerfil() == null || usuario.getPerfil().trim().isEmpty()) {
            usuario.setPerfil("OPERADOR");
        }

        return usuarioRepository.save(usuario);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        Optional<Usuario> optional = usuarioRepository.findById(id);
        if (!optional.isPresent()) {
            throw new IllegalArgumentException("Usuário não encontrado.");
        }
        return optional.get();
    }

    @Transactional
    public Usuario atualizar(Long id, Usuario dadosAtualizados) {
        Usuario existente = buscarPorId(id);
        existente.setNomeCompleto(dadosAtualizados.getNomeCompleto());
        existente.setEmail(dadosAtualizados.getEmail());
        existente.setLogin(dadosAtualizados.getLogin());
        existente.setSenha(dadosAtualizados.getSenha());

        if (dadosAtualizados.getPerfil() != null && !dadosAtualizados.getPerfil().trim().isEmpty()) {
            existente.setPerfil(dadosAtualizados.getPerfil());
        }

        return usuarioRepository.save(existente);
    }

    @Transactional
    public void deletar(Long id) {
        Usuario usuario = buscarPorId(id);
        usuarioRepository.delete(usuario);
    }

    public Usuario autenticar(String login, String senha) {
        if (login == null || senha == null) {
            throw new IllegalArgumentException("Login e senha são obrigatórios.");
        }

        Usuario usuario = usuarioRepository.findByLogin(login);
        if (usuario == null || !usuario.verificarSenha(senha)) {
            throw new IllegalArgumentException("Usuário ou senha inválidos.");
        }

        return usuario;
    }
}
