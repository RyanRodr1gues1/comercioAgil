package comercioagil.servicos;

import comercioagil.excecoes.AutenticacaoException;
import comercioagil.excecoes.DadosDuplicadosException;
import comercioagil.excecoes.RecursoNaoEncontradoException;
import comercioagil.excecoes.RegraNegocioException;
import comercioagil.modelos.Usuario;
import comercioagil.repositorio.UsuarioRepository;
import comercioagil.util.ValidadorDados;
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
        if (usuario == null) {
            throw new RegraNegocioException("Os dados do usuário são obrigatórios.");
        }

        if (usuario.getNomeCompleto() == null || usuario.getNomeCompleto().trim().length() < 3) {
            throw new RegraNegocioException("O nome completo é obrigatório e deve ter pelo menos 3 caracteres.");
        }

        if (usuario.getCpf() == null || !ValidadorDados.isCpfValido(usuario.getCpf())) {
            throw new RegraNegocioException("CPF inválido. Informe um CPF verdadeiro com 11 dígitos.");
        }
        String cpfFormatado = ValidadorDados.formatarCpf(usuario.getCpf());
        if (usuarioRepository.findByCpf(cpfFormatado) != null) {
            throw new DadosDuplicadosException("Já existe um usuário cadastrado com este CPF.");
        }

        if (usuario.getEmail() == null || !ValidadorDados.isEmailValido(usuario.getEmail())) {
            throw new RegraNegocioException("Informe um endereço de e-mail válido.");
        }
        String emailLimpo = usuario.getEmail().trim().toLowerCase();
        if (usuarioRepository.findByEmailIgnoreCase(emailLimpo) != null) {
            throw new DadosDuplicadosException("Já existe um usuário cadastrado com este e-mail.");
        }

        if (usuario.getLogin() == null || usuario.getLogin().trim().length() < 3) {
            throw new RegraNegocioException("O login é obrigatório e deve ter pelo menos 3 caracteres.");
        }
        String loginLimpo = usuario.getLogin().trim();
        if (loginLimpo.contains(" ")) {
            throw new RegraNegocioException("O login não pode conter espaços em branco.");
        }
        if (usuarioRepository.findByLoginIgnoreCase(loginLimpo) != null) {
            throw new DadosDuplicadosException("Este login já está em uso. Escolha outro nome de usuário.");
        }

        if (usuario.getSenha() == null || usuario.getSenha().trim().length() < 4) {
            throw new RegraNegocioException("A senha é obrigatória e deve ter no mínimo 4 caracteres.");
        }
        if (usuario.getSenha().contains(" ")) {
            throw new RegraNegocioException("A senha não pode conter espaços em branco.");
        }
        if (usuario.getSenha().equalsIgnoreCase(loginLimpo)) {
            throw new RegraNegocioException("A senha não pode ser igual ao login do usuário.");
        }
        if (usuarioRepository.findBySenha(usuario.getSenha()) != null) {
            throw new DadosDuplicadosException("Esta senha já está em uso por outro usuário. Escolha uma senha diferente.");
        }

        String perfilFinal = "OPERADOR";
        if (usuario.getPerfil() != null && !usuario.getPerfil().trim().isEmpty()) {
            perfilFinal = usuario.getPerfil().trim().toUpperCase();
            if (!perfilFinal.equals("OPERADOR") && !perfilFinal.equals("PROPRIETARIO")) {
                throw new RegraNegocioException("Perfil inválido. Utilize OPERADOR ou PROPRIETARIO.");
            }
        }

        usuario.setNomeCompleto(usuario.getNomeCompleto().trim());
        usuario.setCpf(cpfFormatado);
        usuario.setEmail(emailLimpo);
        usuario.setLogin(loginLimpo);
        usuario.setPerfil(perfilFinal);

        return usuarioRepository.save(usuario);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        if (id == null) {
            throw new RegraNegocioException("O ID do usuário é obrigatório.");
        }
        Optional<Usuario> optional = usuarioRepository.findById(id);
        if (!optional.isPresent()) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado para o ID " + id + ".");
        }
        return optional.get();
    }

    @Transactional
    public Usuario atualizar(Long id, Usuario dadosAtualizados) {
        Usuario existente = buscarPorId(id);

        if (dadosAtualizados.getNomeCompleto() == null || dadosAtualizados.getNomeCompleto().trim().length() < 3) {
            throw new RegraNegocioException("O nome completo deve ter pelo menos 3 caracteres.");
        }

        if (dadosAtualizados.getCpf() == null || !ValidadorDados.isCpfValido(dadosAtualizados.getCpf())) {
            throw new RegraNegocioException("CPF inválido. Informe um CPF verdadeiro.");
        }
        String cpfFormatado = ValidadorDados.formatarCpf(dadosAtualizados.getCpf());
        Usuario outroCpf = usuarioRepository.findByCpf(cpfFormatado);
        if (outroCpf != null && !outroCpf.getIdUsuario().equals(id)) {
            throw new DadosDuplicadosException("Este CPF já pertence a outro usuário.");
        }

        if (dadosAtualizados.getEmail() == null || !ValidadorDados.isEmailValido(dadosAtualizados.getEmail())) {
            throw new RegraNegocioException("Informe um e-mail válido.");
        }
        String emailLimpo = dadosAtualizados.getEmail().trim().toLowerCase();
        Usuario outroEmail = usuarioRepository.findByEmailIgnoreCase(emailLimpo);
        if (outroEmail != null && !outroEmail.getIdUsuario().equals(id)) {
            throw new DadosDuplicadosException("Este e-mail já pertence a outro usuário.");
        }

        if (dadosAtualizados.getLogin() == null || dadosAtualizados.getLogin().trim().length() < 3) {
            throw new RegraNegocioException("O login deve ter pelo menos 3 caracteres.");
        }
        String loginLimpo = dadosAtualizados.getLogin().trim();
        if (loginLimpo.contains(" ")) {
            throw new RegraNegocioException("O login não pode conter espaços em branco.");
        }
        Usuario outroLogin = usuarioRepository.findByLoginIgnoreCase(loginLimpo);
        if (outroLogin != null && !outroLogin.getIdUsuario().equals(id)) {
            throw new DadosDuplicadosException("Este login já está em uso por outro usuário.");
        }

        if (dadosAtualizados.getSenha() != null && !dadosAtualizados.getSenha().trim().isEmpty()) {
            if (dadosAtualizados.getSenha().trim().length() < 4) {
                throw new RegraNegocioException("A nova senha deve ter no mínimo 4 caracteres.");
            }
            if (dadosAtualizados.getSenha().contains(" ")) {
                throw new RegraNegocioException("A senha não pode conter espaços em branco.");
            }
            if (dadosAtualizados.getSenha().equalsIgnoreCase(loginLimpo)) {
                throw new RegraNegocioException("A senha não pode ser igual ao login.");
            }
            if (dadosAtualizados.getSenha().equals(existente.getSenha())) {
                throw new DadosDuplicadosException("A nova senha não pode ser igual à senha atual.");
            }
            Usuario outraSenha = usuarioRepository.findBySenha(dadosAtualizados.getSenha());
            if (outraSenha != null && !outraSenha.getIdUsuario().equals(id)) {
                throw new DadosDuplicadosException("Esta senha já está sendo utilizada por outro usuário.");
            }
            existente.setSenha(dadosAtualizados.getSenha());
        }

        if (dadosAtualizados.getPerfil() != null && !dadosAtualizados.getPerfil().trim().isEmpty()) {
            String perfilNovo = dadosAtualizados.getPerfil().trim().toUpperCase();
            if (!perfilNovo.equals("OPERADOR") && !perfilNovo.equals("PROPRIETARIO")) {
                throw new RegraNegocioException("Perfil inválido. Utilize OPERADOR ou PROPRIETARIO.");
            }
            existente.setPerfil(perfilNovo);
        }

        existente.setNomeCompleto(dadosAtualizados.getNomeCompleto().trim());
        existente.setCpf(cpfFormatado);
        existente.setEmail(emailLimpo);
        existente.setLogin(loginLimpo);

        return usuarioRepository.save(existente);
    }

    @Transactional
    public void deletar(Long id) {
        if (id != null && id == 1L) {
            throw new RegraNegocioException("Não é permitido excluir o proprietário principal do sistema.");
        }
        Usuario usuario = buscarPorId(id);
        usuarioRepository.delete(usuario);
    }

    public Usuario autenticar(String login, String senha) {
        if (login == null || login.trim().isEmpty() || senha == null || senha.trim().isEmpty()) {
            throw new RegraNegocioException("Login e senha são obrigatórios para autenticação.");
        }

        String identificador = login.trim();
        Usuario usuario = usuarioRepository.findByLoginIgnoreCase(identificador);
        if (usuario == null) {
            usuario = usuarioRepository.findByEmailIgnoreCase(identificador);
        }

        if (usuario == null || !usuario.verificarSenha(senha)) {
            throw new AutenticacaoException("Usuário ou senha inválidos.");
        }

        return usuario;
    }
}
