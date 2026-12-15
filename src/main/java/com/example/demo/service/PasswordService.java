package com.example.demo.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Cifrado de contraseñas con BCrypt.
 * Acepta contraseñas antiguas guardadas en texto plano para poder migrarlas
 * a hash la primera vez que el usuario inicia sesión.
 */
@Service
public class PasswordService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public String hash(String raw) {
        return encoder.encode(raw);
    }

    public boolean isHashed(String stored) {
        return stored != null && stored.matches("^\\$2[aby]\\$\\d{2}\\$.{53}$");
    }

    public boolean matches(String raw, String stored) {
        if (raw == null || stored == null) return false;
        if (isHashed(stored)) return encoder.matches(raw, stored);
        // Contraseña heredada en texto plano: comparación en tiempo constante
        return MessageDigest.isEqual(raw.getBytes(StandardCharsets.UTF_8), stored.getBytes(StandardCharsets.UTF_8));
    }
}
