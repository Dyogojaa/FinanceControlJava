package br.com.financecontrol.usuario.service;

import br.com.financecontrol.usuario.dto.UsuarioCadastroDTO;
import br.com.financecontrol.usuario.dto.UsuarioRespostaDTO;
import br.com.financecontrol.usuario.entity.PapelUsuario;
import br.com.financecontrol.usuario.entity.Usuario;
import br.com.financecontrol.usuario.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioRespostaDTO cadastrar(UsuarioCadastroDTO dto) {
        String email = dto.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Já existe um usuário cadastrado com este e-mail.");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome().trim());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(dto.senha()));
        // Cadastro público nunca permite escolher ADMIN. A promoção inicial é manual e documentada.
        usuario.setPapel(PapelUsuario.USER);
        usuario.setAtivo(true);
        return paraResposta(repository.save(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioRespostaDTO buscarPorEmail(String email) {
        return repository.findByEmailIgnoreCase(email)
                .map(this::paraResposta)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }

    private UsuarioRespostaDTO paraResposta(Usuario u) {
        return new UsuarioRespostaDTO(u.getId(), u.getNome(), u.getEmail(), u.getPapel());
    }
}
