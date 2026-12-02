package com.example.mssonoraadmin.service;

public interface AdminService {

    void banearPublicacion(Long id, String rol);

    void desbanearPublicacion(Long id, String rol);

    void eliminarComentario(Long id, String rol);

    void convertirModerador(Long id, String rol);

    void eliminarUsuario(Long id, String rol);
}
