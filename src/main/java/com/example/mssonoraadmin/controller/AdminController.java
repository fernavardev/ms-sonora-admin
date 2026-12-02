package com.example.mssonoraadmin.controller;

import com.example.mssonoraadmin.service.AdminService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    @PutMapping("/publicaciones/{id}/banear")
    public ResponseEntity<Void> banearPublicacion(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", required = false) String rol) {

        adminService.banearPublicacion(id, rol);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/publicaciones/{id}/desbanear")
    public ResponseEntity<Void> desbanearPublicacion(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", required = false) String rol) {

        adminService.desbanearPublicacion(id, rol);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/comentarios/{id}")
    public ResponseEntity<Void> eliminarComentario(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", required = false) String rol) {

        adminService.eliminarComentario(id, rol);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/usuarios/{id}/moderador")
    public ResponseEntity<Void> convertirModerador(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", required = false) String rol) {

        adminService.convertirModerador(id, rol);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> eliminarUsuario(
            @PathVariable Long id,
            @RequestHeader(value = "X-Rol", required = false) String rol) {

        adminService.eliminarUsuario(id, rol);
        return ResponseEntity.noContent().build();
    }
}
