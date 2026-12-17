package com.jjpublicidade.jjrota.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// Login do administrador (só o dono da JJ Publicidade)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // Chaves (tokens) de quem fez login. Ficam na memória:
    // se o servidor reiniciar, é só entrar de novo.
    public static final Set<String> TOKENS = ConcurrentHashMap.newKeySet();

    // Vêm das variáveis de ambiente do Render (nunca ficam no GitHub).
    // No PC, sem as variáveis, valem estes padrões só para testar.
    @Value("${ADMIN_EMAIL:admin@jjrota.com}")
    private String emailAdmin;

    @Value("${ADMIN_SENHA:jjrota123}")
    private String senhaAdmin;

    public record LoginRequest(String email, String senha) {}

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest req) {
        boolean emailOk = req.email() != null && emailAdmin.equalsIgnoreCase(req.email().trim());
        // Compara a senha em tempo constante (evita ataque por tempo de resposta)
        boolean senhaOk = req.senha() != null && MessageDigest.isEqual(
                senhaAdmin.getBytes(StandardCharsets.UTF_8),
                req.senha().getBytes(StandardCharsets.UTF_8));

        if (!emailOk || !senhaOk) {
            // Mensagem genérica: não conta se o erro foi no e-mail ou na senha
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos");
        }
        String token = UUID.randomUUID().toString();
        TOKENS.add(token);
        return Map.of("token", token);
    }

    @PostMapping("/sair")
    public void sair(@RequestHeader(value = "Authorization", required = false) String auth) {
        if (auth != null && auth.startsWith("Bearer ")) {
            TOKENS.remove(auth.substring(7));
        }
    }
}