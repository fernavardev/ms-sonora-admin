package com.example.mssonoraadmin.dto;

public record PublicacionDTO(
        Long id,
        Long usuarioId,
        CategoriaDTO categoria,
        String titulo,
        String contenido,
        Boolean baneado) {
}
