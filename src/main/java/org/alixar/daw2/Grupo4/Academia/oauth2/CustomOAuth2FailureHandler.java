package org.alixar.daw2.Grupo4.Academia.oauth2;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Se ejecuta cuando falla el login con un proveedor (el usuario cancela, no hay email,
 * el email ya existe, usuario deshabilitado...). Guarda un mensaje y vuelve a /login.
 */
@Component
public class CustomOAuth2FailureHandler implements AuthenticationFailureHandler {

    public static final String LOGIN_ERROR = "LOGIN_ERROR";
    private static final Logger log = LoggerFactory.getLogger(CustomOAuth2FailureHandler.class);

    @Override
    public void onAuthenticationFailure(HttpServletRequest req, HttpServletResponse res,
                                        AuthenticationException ex) throws IOException {
        String code = ex instanceof OAuth2AuthenticationException o ? o.getError().getErrorCode() : "unknown";
        log.warn("Fallo OAuth2 ({}): {}", code, ex.getMessage(), ex);

        String msg = switch (code) {
            case "access_denied" -> "Has cancelado el inicio de sesión con el proveedor.";
            case "user_disabled" -> "Tu usuario está deshabilitado.";
            case "invalid_user_info" -> "El proveedor no ha devuelto tu email. Revisa los permisos e inténtalo de nuevo.";
            case "email_in_use" -> "Ya existe un usuario con ese email. Inicia sesión con tu contraseña.";
            case "server_error" -> "Error interno al guardar tu usuario. Revisa el log del servidor.";
            default -> "No se ha podido iniciar sesión con el proveedor (código: " + code + "). Inténtalo de nuevo.";
        };
        req.getSession(true).setAttribute(LOGIN_ERROR, msg);
        res.sendRedirect(req.getContextPath() + "/login");
    }
}