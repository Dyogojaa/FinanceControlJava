package br.com.financecontrol.auth.controller;

import br.com.financecontrol.auth.dto.LoginDTO;
import br.com.financecontrol.auth.dto.TokenRespostaDTO;
import br.com.financecontrol.auth.service.JwtService;
import br.com.financecontrol.usuario.dto.UsuarioCadastroDTO;
import br.com.financecontrol.usuario.dto.UsuarioRespostaDTO;
import br.com.financecontrol.usuario.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
                          UsuarioService usuarioService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioRespostaDTO registrar(@Valid @RequestBody UsuarioCadastroDTO dto) {
        return usuarioService.cadastrar(dto);
    }

    @PostMapping("/login")
    public TokenRespostaDTO login(@Valid @RequestBody LoginDTO dto) {
        Authentication autenticacao = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.email().trim().toLowerCase(), dto.senha()));
        UserDetails principal = (UserDetails) autenticacao.getPrincipal();
        UsuarioRespostaDTO usuario = usuarioService.buscarPorEmail(principal.getUsername());
        return new TokenRespostaDTO("Bearer", jwtService.gerarToken(principal),
                jwtService.getExpiracaoMs(), usuario);
    }
}
