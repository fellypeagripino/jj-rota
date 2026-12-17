package com.jjpublicidade.jjrota.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.jjpublicidade.jjrota.controller.AuthController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// "Porteiro": só deixa passar quem mandou uma chave (token) válida
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        // O navegador manda um OPTIONS antes (checagem do CORS): deixa passar
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // Procura "Authorization: Bearer <chave>" no pedido
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")
                && AuthController.TOKENS.contains(auth.substring(7))) {
            return true; // chave válida: pode entrar
        }

        // Sem chave ou chave inválida: 401
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"erro\":\"Faça login para continuar\"}");
        return false;
    }
}