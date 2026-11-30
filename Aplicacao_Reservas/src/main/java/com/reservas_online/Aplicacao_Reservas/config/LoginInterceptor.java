package com.reservas_online.Aplicacao_Reservas.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        if (!isLogged(request)) {
            response.sendRedirect("/login");
            return false;
        }
        return true;
    }

    private boolean isLogged(HttpServletRequest request) {
        var session = request.getSession(false);
        return session != null && session.getAttribute("usuarioLogado") != null;
    }
}
