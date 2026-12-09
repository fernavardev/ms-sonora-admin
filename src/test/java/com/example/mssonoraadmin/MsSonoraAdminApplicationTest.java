package com.example.mssonoraadmin;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.*;

class MsSonoraAdminApplicationTest {

    @Test
    void mainIniciaAplicacionSpringBoot() {
        String[] args = {};

        try (var spring = mockStatic(SpringApplication.class)) {
            MsSonoraAdminApplication.main(args);

            spring.verify(() ->
                    SpringApplication.run(
                            MsSonoraAdminApplication.class, args));
        }
    }
}