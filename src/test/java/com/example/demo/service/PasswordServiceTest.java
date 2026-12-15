package com.example.demo.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordServiceTest {

    private final PasswordService service = new PasswordService();

    @Test
    void cifraYVerificaConBcrypt() {
        String hash = service.hash("clave-segura");
        assertTrue(service.isHashed(hash));
        assertNotEquals("clave-segura", hash);
        assertTrue(service.matches("clave-segura", hash));
        assertFalse(service.matches("otra", hash));
    }

    @Test
    void aceptaClaveHeredadaEnTextoPlanoParaMigrarla() {
        assertFalse(service.isHashed("texto-plano"));
        assertTrue(service.matches("texto-plano", "texto-plano"));
        assertFalse(service.matches("texto-plano2", "texto-plano"));
    }

    @Test
    void rechazaValoresNulos() {
        assertFalse(service.matches(null, "x"));
        assertFalse(service.matches("x", null));
    }
}
