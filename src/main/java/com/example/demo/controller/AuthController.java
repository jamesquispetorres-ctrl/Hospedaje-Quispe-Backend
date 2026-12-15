package com.example.demo.controller;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.model.entity.Usuario;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.PasswordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordService passwordService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        String user = request.getUsuario() != null ? request.getUsuario().trim() : "";
        String pass = request.getClave() != null ? request.getClave().trim() : "";

        // Las credenciales viven solo en la base de datos (nunca en el código)
        Optional<Usuario> usuarioDb = usuarioRepository.findByUsernameIgnoreCase(user);
        if (usuarioDb.isEmpty()) {
            usuarioDb = usuarioRepository.findByEmailIgnoreCase(user);
        }

        if (usuarioDb.isPresent()
                && Boolean.TRUE.equals(usuarioDb.get().getActivo())
                && passwordService.matches(pass, usuarioDb.get().getPassword())) {
            Usuario u = usuarioDb.get();

            // Migración transparente: si la clave seguía en texto plano, se guarda cifrada
            if (!passwordService.isHashed(u.getPassword())) {
                u.setPassword(passwordService.hash(pass));
                usuarioRepository.save(u);
                log.info("Contraseña del usuario {} migrada a BCrypt", u.getUsername());
            }

            String nombre = u.getNombre();
            String username = u.getUsername();
            String email = u.getEmail();
            String rol = u.getRol();

            AuthResponse response = AuthResponse.builder()
                    .success(true)
                    .mensaje("Autenticación exitosa en Base de Datos Real")
                    .token("prod-auth-token-" + System.currentTimeMillis())
                    .nombre(nombre)
                    .usuario(username)
                    .email(email)
                    .rol(rol)
                    .isDemo(false)
                    .build();

            log.info("Inicio de sesión exitoso para usuario: {}", username);
            return ResponseEntity.ok(response);
        }

        log.warn("Intento de inicio de sesión fallido para: {}", user);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                AuthResponse.builder()
                        .success(false)
                        .mensaje("Credenciales incorrectas. Verifique su usuario y contraseña.")
                        .build()
        );
    }

    @PostMapping("/demo")
    public ResponseEntity<AuthResponse> loginDemo() {
        AuthResponse response = AuthResponse.builder()
                .success(true)
                .mensaje("Acceso Demo H2 activado")
                .token("demo-h2-token-" + System.currentTimeMillis())
                .nombre("Administrador Demo")
                .usuario("demo_user")
                .rol("Modo Demostración (H2)")
                .isDemo(true)
                .avatarUrl("/demo-avatar.jpg")
                .build();

        log.info("Sesión Demo H2 activada");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/demo")
    public ResponseEntity<AuthResponse> getDemoInfo() {
        return loginDemo();
    }
}
