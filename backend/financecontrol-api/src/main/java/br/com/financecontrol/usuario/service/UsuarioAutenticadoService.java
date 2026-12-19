
package br.com.financecontrol.usuario.service;

import br.com.financecontrol.usuario.entity.Usuario;
import br.com.financecontrol.usuario.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioAutenticadoService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioAutenticadoService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario obterUsuario() {
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao == null
                || !autenticacao.isAuthenticated()
                || autenticacao.getName() == null
                || "anonymousUser".equals(autenticacao.getName())) {

            throw new AccessDeniedException("Usuário não autenticado.");
        }

        return usuarioRepository.findByEmailIgnoreCase(autenticacao.getName())
                .orElseThrow(() -> new AccessDeniedException(
                        "Usuário autenticado não encontrado."
                ));
    }
}
