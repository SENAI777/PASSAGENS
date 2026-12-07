package com.reservas_online.Aplicacao_Reservas.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.reservas_online.Aplicacao_Reservas.model.Usuario;
import com.reservas_online.Aplicacao_Reservas.service.TokenAutenticacaoService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final TokenAutenticacaoService tokenService;

    public LoginInterceptor(TokenAutenticacaoService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        if (isApiRequest(request)) {
            return validarToken(request, response);
        }
        if (!isLogged(request)) {
            response.sendRedirect("/login");
            return false;
        }
        return true;
    }

    private boolean validarToken(HttpServletRequest request, HttpServletResponse response)
            throws java.io.IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || authorization.length() <= "Bearer ".length()
                || !authorization.regionMatches(true, 0, "Bearer ", 0, "Bearer ".length())) {
            return unauthorized(response);
        }

        String token = authorization.substring("Bearer ".length()).trim();
        if (token.isEmpty() || token.chars().anyMatch(Character::isWhitespace)) {
            return unauthorized(response);
        }

        var usuario = tokenService.buscarUsuario(token);
        if (usuario.isEmpty()) {
            return unauthorized(response);
        }
        return setAuthenticatedUser(request, usuario.get(), token);
    }

    private boolean setAuthenticatedUser(HttpServletRequest request, Usuario usuario, String token) {
        request.setAttribute("authenticatedUser", usuario);
        request.setAttribute("accessToken", token);
        return true;
    }

    private boolean unauthorized(HttpServletResponse response) throws java.io.IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setHeader("WWW-Authenticate", "Bearer");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"erro\":\"Token ausente, inválido ou expirado.\"}");
        return false;
    }

    private boolean isApiRequest(HttpServletRequest request) {
        return request.getRequestURI().startsWith(request.getContextPath() + "/api/");
    }

    private boolean isLogged(HttpServletRequest request) {
        var session = request.getSession(false);
        return session != null && session.getAttribute("usuarioLogado") != null;
    }
}
