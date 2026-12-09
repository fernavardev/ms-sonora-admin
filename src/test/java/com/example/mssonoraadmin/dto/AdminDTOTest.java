package com.example.mssonoraadmin.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdminDTOTest {

    @Test
    void categoriaDTOConservaIdentificador() {
        var categoria = new CategoriaDTO(1L);

        assertEquals(1L, categoria.id());
    }

    @Test
    void publicacionDTOConservaTodosSusComponentes() {
        var categoria = new CategoriaDTO(2L);

        var publicacion = new PublicacionDTO(
                1L,
                3L,
                categoria,
                "Titulo",
                "Contenido",
                false);

        assertEquals(1L, publicacion.id());
        assertEquals(3L, publicacion.usuarioId());
        assertEquals(categoria, publicacion.categoria());
        assertEquals("Titulo", publicacion.titulo());
        assertEquals("Contenido", publicacion.contenido());
        assertFalse(publicacion.baneado());
    }

    @Test
    void usuarioDTOConservaTodosSusComponentes() {
        var usuario = new UsuarioDTO(
                1L,
                "Usuario",
                "nickname",
                "usuario@correo.cl",
                "ADMIN");

        assertEquals(1L, usuario.id());
        assertEquals("Usuario", usuario.nombre());
        assertEquals("nickname", usuario.nickname());
        assertEquals("usuario@correo.cl", usuario.correo());
        assertEquals("ADMIN", usuario.rol());
    }
}