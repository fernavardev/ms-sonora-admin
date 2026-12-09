package com.example.mssonoraadmin.security;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigTest {

    @Configuration
    @EnableWebSecurity
    static class ConfiguracionSeguridadPrueba {
    }

    @Test
    void debeConstruirCadenaDeFiltrosHttp() {
        try (var contexto = new AnnotationConfigWebApplicationContext()) {
            contexto.setServletContext(new MockServletContext());

            contexto.register(
                    ConfiguracionSeguridadPrueba.class,
                    SecurityConfig.class
            );

            contexto.refresh();

            var cadena = contexto.getBean(SecurityFilterChain.class);

            assertNotNull(cadena);
            assertFalse(cadena.getFilters().isEmpty());

            assertTrue(cadena.getFilters().stream()
                    .anyMatch(AuthorizationFilter.class::isInstance));

            assertFalse(cadena.getFilters().stream()
                    .anyMatch(CsrfFilter.class::isInstance));

            assertFalse(cadena.getFilters().stream()
                    .anyMatch(BasicAuthenticationFilter.class::isInstance));

            assertFalse(cadena.getFilters().stream()
                    .anyMatch(UsernamePasswordAuthenticationFilter.class::isInstance));
        }
    }
}