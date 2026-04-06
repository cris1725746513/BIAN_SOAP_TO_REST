package com.bian.integration.consumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = ConsumerApplication.class)
@DisplayName("ConsumerApplication - Context Load Test")
class ConsumerApplicationTests {

    @Test
    @DisplayName("El contexto de Spring debe cargarse correctamente")
    void contextLoads() {
        // Verifica que todos los beans se inicializan sin errores
    }
}

