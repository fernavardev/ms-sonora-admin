package com.example.mssonoraadmin.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class AdminServiceImplTest {

    private static final String USUARIOS_URL =
            "http://usuarios.test";

    private static final String PUBLICACIONES_URL =
            "http://publicaciones.test";

    private MockRestServiceServer usuariosServer;
    private MockRestServiceServer publicacionesServer;

    private AdminServiceImpl servicio;

    @BeforeEach
    void configurar() {
        RestClient.Builder usuariosBuilder = RestClient.builder();
        RestClient.Builder publicacionesBuilder = RestClient.builder();

        usuariosServer = MockRestServiceServer
                .bindTo(usuariosBuilder).build();

        publicacionesServer = MockRestServiceServer
                .bindTo(publicacionesBuilder).build();

        try (var restClient = mockStatic(RestClient.class)) {
            restClient.when(RestClient::builder)
                    .thenReturn(usuariosBuilder, publicacionesBuilder);

            servicio = new AdminServiceImpl(
                    USUARIOS_URL,
                    PUBLICACIONES_URL);
        }
    }

    @AfterEach
    void verificarSolicitudes() {
        usuariosServer.verify();
        publicacionesServer.verify();
    }

    @Test
    void banearPublicacionActualizaEstado() {
        verificarCambioBaneo(false, true);

        servicio.banearPublicacion(1L, "ADMIN");
    }

    @Test
    void desbanearPublicacionActualizaEstado() {
        verificarCambioBaneo(true, false);

        servicio.desbanearPublicacion(1L, "ADMIN");
    }

    private void verificarCambioBaneo(
            boolean estadoOriginal, boolean estadoNuevo) {

        String original = """
                {
                    "id": 1,
                    "usuarioId": 2,
                    "categoria": {"id": 3},
                    "titulo": "Titulo",
                    "contenido": "Contenido",
                    "baneado": %s
                }
                """.formatted(estadoOriginal);

        String actualizado = """
                {
                    "id": 1,
                    "usuarioId": 2,
                    "categoria": {"id": 3},
                    "titulo": "Titulo",
                    "contenido": "Contenido",
                    "baneado": %s
                }
                """.formatted(estadoNuevo);

        String url = PUBLICACIONES_URL + "/api/publicaciones/1";

        publicacionesServer.expect(requestTo(url))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        original, MediaType.APPLICATION_JSON));

        publicacionesServer.expect(requestTo(url))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(content().json(actualizado))
                .andRespond(withNoContent());
    }

    @Test
    void eliminarComentarioDelegaEnPublicaciones() {
        publicacionesServer.expect(requestTo(
                        PUBLICACIONES_URL + "/api/comentarios/1"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withNoContent());

        servicio.eliminarComentario(1L, "ADMIN");
    }

    @Test
    void convertirModeradorActualizaRolYConservaDatos() {
        String original = """
                {
                    "id": 1,
                    "nombre": "Usuario",
                    "nickname": "nickname",
                    "correo": "usuario@correo.cl",
                    "rol": "USUARIO"
                }
                """;

        String actualizado = """
                {
                    "id": 1,
                    "nombre": "Usuario",
                    "nickname": "nickname",
                    "correo": "usuario@correo.cl",
                    "rol": "ADMIN"
                }
                """;

        String url = USUARIOS_URL + "/api/usuarios/1";

        usuariosServer.expect(requestTo(url))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        original, MediaType.APPLICATION_JSON));

        usuariosServer.expect(requestTo(url))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(content().json(actualizado))
                .andRespond(withNoContent());

        servicio.convertirModerador(1L, "ADMIN");
    }

    @Test
    void eliminarUsuarioDelegaEnUsuarios() {
        usuariosServer.expect(requestTo(
                        USUARIOS_URL + "/api/usuarios/1"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withNoContent());

        servicio.eliminarUsuario(1L, "ADMIN");
    }

    @Test
    void banearPublicacionRechazaUsuarioNormal() {
        verificarProhibido(() ->
                servicio.banearPublicacion(1L, "USUARIO"));
    }

    @Test
    void desbanearPublicacionRechazaRolNulo() {
        verificarProhibido(() ->
                servicio.desbanearPublicacion(1L, null));
    }

    @Test
    void eliminarComentarioRechazaRolIncorrecto() {
        verificarProhibido(() ->
                servicio.eliminarComentario(1L, "MODERADOR"));
    }

    @Test
    void convertirModeradorRechazaRolVacio() {
        verificarProhibido(() ->
                servicio.convertirModerador(1L, ""));
    }

    @Test
    void eliminarUsuarioRechazaUsuarioNormal() {
        verificarProhibido(() ->
                servicio.eliminarUsuario(1L, "USUARIO"));
    }

    private void verificarProhibido(
            org.junit.jupiter.api.function.Executable operacion) {

        var excepcion = assertThrows(
                ResponseStatusException.class, operacion);

        assertEquals(
                HttpStatus.FORBIDDEN, excepcion.getStatusCode());

        assertEquals(
                "Operacion exclusiva para administradores",
                excepcion.getReason());
    }

    @Test
    void banearPublicacionPropagaErrorRemoto() {
        publicacionesServer.expect(requestTo(
                        PUBLICACIONES_URL + "/api/publicaciones/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        var excepcion = assertThrows(
                HttpClientErrorException.class,
                () -> servicio.banearPublicacion(1L, "ADMIN"));

        assertEquals(
                HttpStatus.NOT_FOUND, excepcion.getStatusCode());
    }
}