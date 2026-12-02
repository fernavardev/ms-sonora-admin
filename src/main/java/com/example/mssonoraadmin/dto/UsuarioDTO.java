package com.example.mssonoraadmin.dto;

public record UsuarioDTO(
        Long id,
        String nombre,
        String nickname,
        String correo,
        String rol) {
}
