package com.example.mssonoraadmin.service;

import com.example.mssonoraadmin.dto.UsuarioDTO;
import com.example.mssonoraadmin.dto.PublicacionDTO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminServiceImpl.class);

    private final RestClient usuariosClient;
    private final RestClient publicacionesClient;

    public AdminServiceImpl(
            @Value("${sonora.usuarios.url}") String usuariosUrl,
            @Value("${sonora.publicaciones.url}") String publicacionesUrl) {

        this.usuariosClient = RestClient.builder()
                .baseUrl(usuariosUrl)
                .build();

        this.publicacionesClient = RestClient.builder()
                .baseUrl(publicacionesUrl)
                .build();
    }

    private void validarAdministrador(String rol) {
        if (!"ADMIN".equals(rol)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Operacion exclusiva para administradores");
        }
    }

    @Override
    public void banearPublicacion(Long id, String rol) {
        cambiarEstadoBaneo(id, rol, true);
    }

    @Override
    public void desbanearPublicacion(Long id, String rol) {
        cambiarEstadoBaneo(id, rol, false);
    }

    private void cambiarEstadoBaneo(Long id, String rol, boolean baneado) {

        validarAdministrador(rol);

        PublicacionDTO publicacion = publicacionesClient.get()
                .uri("/api/publicaciones/{id}", id)
                .retrieve()
                .body(PublicacionDTO.class);

        PublicacionDTO actualizada = new PublicacionDTO(
                publicacion.id(),
                publicacion.usuarioId(),
                publicacion.categoria(),
                publicacion.titulo(),
                publicacion.contenido(),
                baneado);

        publicacionesClient.put()
                .uri("/api/publicaciones/{id}", id)
                .body(actualizada)
                .retrieve()
                .toBodilessEntity();

        logger.info("Publicacion ID: {}, baneado: {}", id, baneado);
    }

    @Override
    public void eliminarComentario(Long id, String rol) {

        validarAdministrador(rol);

        publicacionesClient.delete()
                .uri("/api/comentarios/{id}", id)
                .retrieve()
                .toBodilessEntity();

        logger.info("Comentario eliminado con ID: {}", id);
    }

    @Override
    public void convertirModerador(Long id, String rol) {

        validarAdministrador(rol);

        UsuarioDTO usuario = usuariosClient.get()
                .uri("/api/usuarios/{id}", id)
                .retrieve()
                .body(UsuarioDTO.class);

        UsuarioDTO actualizado = new UsuarioDTO(
                usuario.id(),
                usuario.nombre(),
                usuario.nickname(),
                usuario.correo(),
                "ADMIN");

        usuariosClient.put()
                .uri("/api/usuarios/{id}", id)
                .body(actualizado)
                .retrieve()
                .toBodilessEntity();

        logger.info("Usuario convertido a moderador con ID: {}", id);
    }

    @Override
    public void eliminarUsuario(Long id, String rol) {

        validarAdministrador(rol);

        usuariosClient.delete()
                .uri("/api/usuarios/{id}", id)
                .retrieve()
                .toBodilessEntity();

        logger.info("Usuario eliminado con ID: {}", id);
    }
}
