package com.example.mssonoraadmin.controller;

import com.example.mssonoraadmin.service.AdminService;
import com.example.mssonoraadmin.exception.GlobalExceptionHandler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AdminControllerTest {

    private AdminService servicio;
    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        servicio = mock(AdminService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new AdminController(servicio))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void healthRetornaEstadoCorrecto() throws Exception {
        mockMvc.perform(get("/api/admin/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));

        verifyNoInteractions(servicio);
    }

    @Test
    void banearPublicacionRetornaNoContent() throws Exception {
        mockMvc.perform(put("/api/admin/publicaciones/1/banear")
                        .header("X-Rol", "ADMIN"))
                .andExpect(status().isNoContent());

        verify(servicio).banearPublicacion(1L, "ADMIN");
    }

    @Test
    void desbanearPublicacionRetornaNoContent() throws Exception {
        mockMvc.perform(put("/api/admin/publicaciones/1/desbanear")
                        .header("X-Rol", "ADMIN"))
                .andExpect(status().isNoContent());

        verify(servicio).desbanearPublicacion(1L, "ADMIN");
    }

    @Test
    void eliminarComentarioRetornaNoContent() throws Exception {
        mockMvc.perform(delete("/api/admin/comentarios/2")
                        .header("X-Rol", "ADMIN"))
                .andExpect(status().isNoContent());

        verify(servicio).eliminarComentario(2L, "ADMIN");
    }

    @Test
    void convertirModeradorRetornaNoContent() throws Exception {
        mockMvc.perform(put("/api/admin/usuarios/3/moderador")
                        .header("X-Rol", "ADMIN"))
                .andExpect(status().isNoContent());

        verify(servicio).convertirModerador(3L, "ADMIN");
    }

    @Test
    void eliminarUsuarioRetornaNoContent() throws Exception {
        mockMvc.perform(delete("/api/admin/usuarios/3")
                        .header("X-Rol", "ADMIN"))
                .andExpect(status().isNoContent());

        verify(servicio).eliminarUsuario(3L, "ADMIN");
    }

    @Test
    void operacionConRolIncorrectoRetornaForbidden() throws Exception {
        doThrow(new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Operacion exclusiva para administradores"))
                .when(servicio).banearPublicacion(1L, "USUARIO");

        mockMvc.perform(put("/api/admin/publicaciones/1/banear")
                        .header("X-Rol", "USUARIO"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value(
                        "Operacion exclusiva para administradores"));

        verify(servicio).banearPublicacion(1L, "USUARIO");
    }

    @Test
    void operacionSinEncabezadoRetornaForbidden() throws Exception {
        doThrow(new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Operacion exclusiva para administradores"))
                .when(servicio).eliminarUsuario(3L, null);

        mockMvc.perform(delete("/api/admin/usuarios/3"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value(
                        "Operacion exclusiva para administradores"));

        verify(servicio).eliminarUsuario(3L, null);
    }

    @Test
    void errorRemotoRetornaEstadoCorrespondiente() throws Exception {
        doThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND))
                .when(servicio).desbanearPublicacion(1L, "ADMIN");

        mockMvc.perform(put("/api/admin/publicaciones/1/desbanear")
                        .header("X-Rol", "ADMIN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value(
                        "No se pudo completar la operacion administrativa"));

        verify(servicio).desbanearPublicacion(1L, "ADMIN");
    }

    @Test
    void microservicioNoDisponibleRetornaServiceUnavailable()
            throws Exception {

        doThrow(new ResourceAccessException("Conexion no disponible"))
                .when(servicio).eliminarComentario(2L, "ADMIN");

        mockMvc.perform(delete("/api/admin/comentarios/2")
                        .header("X-Rol", "ADMIN"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.mensaje").value(
                        "Microservicio SONORA no disponible"));

        verify(servicio).eliminarComentario(2L, "ADMIN");
    }
}