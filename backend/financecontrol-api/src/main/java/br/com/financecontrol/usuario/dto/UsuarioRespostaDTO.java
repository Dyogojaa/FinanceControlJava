package br.com.financecontrol.usuario.dto;

import br.com.financecontrol.usuario.entity.PapelUsuario;

public record UsuarioRespostaDTO(Long id, String nome, String email, PapelUsuario papel) {}
