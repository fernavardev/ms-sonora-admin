package com.example.mssonoraadmin.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    @Test
    void manejarEstadoRetornaEstadoYMensaje() {
        var excepcion = new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Operacion exclusiva para administradores");

        var respuesta = handler.manejarEstado(excepcion);

        assertEquals(HttpStatus.FORBIDDEN, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(
                "Operacion exclusiva para administradores",
                respuesta.getBody().get("mensaje"));
    }

    @Test
    void manejarErrorRemotoConservaEstadoHttp() {
        var excepcion = mock(RestClientResponseException.class);

        when(excepcion.getStatusCode())
                .thenReturn(HttpStatus.NOT_FOUND);

        var respuesta = handler.manejarErrorRemoto(excepcion);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(
                "No se pudo completar la operacion administrativa",
                respuesta.getBody().get("mensaje"));
    }

    @Test
    void manejarConexionRetornaServicioNoDisponible() {
        var excepcion = new ResourceAccessException("Conexion fallida");

        var respuesta = handler.manejarConexion(excepcion);

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                respuesta.getStatusCode());

        assertNotNull(respuesta.getBody());
        assertEquals(
                "Microservicio SONORA no disponible",
                respuesta.getBody().get("mensaje"));
    }
}