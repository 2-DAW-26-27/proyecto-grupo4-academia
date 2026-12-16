package org.alixar.daw2.Grupo4.Academia.controllers;

import org.alixar.daw2.Grupo4.Academia.oauth2.CustomOAuth2FailureHandler;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(Authentication authentication, HttpSession session, Model model) {
        // Si ya hay sesión iniciada no tiene sentido ver el login: al inicio
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }

        // Mensaje de error dejado por CustomOAuth2FailureHandler (login con proveedor)
        Object msg = session.getAttribute(CustomOAuth2FailureHandler.LOGIN_ERROR);
        if (msg != null) {
            model.addAttribute("errorOAuth", msg);
            session.removeAttribute(CustomOAuth2FailureHandler.LOGIN_ERROR);
        }
        return "login";
    }
}