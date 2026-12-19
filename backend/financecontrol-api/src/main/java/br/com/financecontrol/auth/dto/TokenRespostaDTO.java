package br.com.financecontrol.auth.dto;

import br.com.financecontrol.usuario.dto.UsuarioRespostaDTO;

public record TokenRespostaDTO(String tipo, String token, long expiracaoMs, UsuarioRespostaDTO usuario) {}
