package com.krisbelgv.consultorio;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.modulith.core.ApplicationModules;

@SpringBootTest
public class ModularityTest {

    @Test
    void verificaEstructuraDeModulos() {
        ApplicationModules.of(ConsultorioApplication.class).verify();
    }
}
