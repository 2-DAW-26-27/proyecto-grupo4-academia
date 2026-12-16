package org.alixar.daw2.Grupo4.Academia.oauth2;

import java.io.IOException;
import java.util.Optional;

import org.alixar.daw2.Grupo4.Academia.controllers.RegistrationController;
import org.alixar.daw2.Grupo4.Academia.entities.User;
import org.alixar.daw2.Grupo4.Academia.repository.UserRepository;
import org.alixar.daw2.Grupo4.Academia.service.OAuth2AccountService;
import org.alixar.daw2.Grupo4.Academia.service.SignInService;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    public static final String LINKING_USER_ID = "LINKING_USER_ID";
    public static final String LINK_OK = "LINK_OK";
    public static final String LINK_ERROR = "LINK_ERROR";

    private final OAuth2AccountService accounts;
    private final SignInService signIn;
    private final UserRepository users;
    private final CustomOAuth2FailureHandler failure;

    public CustomOAuth2SuccessHandler(OAuth2AccountService accounts, SignInService signIn,
                                      UserRepository users, CustomOAuth2FailureHandler failure) {
        this.accounts = accounts;
        this.signIn = signIn;
        this.users = users;
        this.failure = failure;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest req, HttpServletResponse res,
                                        Authentication authentication) throws IOException {
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        OAuth2UserInfo info = OAuth2UserInfoFactory.from(
                token.getAuthorizedClientRegistrationId(), token.getPrincipal());
        HttpSession session = req.getSession();

        // Caso A: usuario con sesión que está vinculando una cuenta
        Long linkingUserId = (Long) session.getAttribute(LINKING_USER_ID);
        if (linkingUserId != null) {
            session.removeAttribute(LINKING_USER_ID);
            User owner = users.findById(linkingUserId).orElseThrow();
            try {
                accounts.link(linkingUserId, PendingOAuth2Registration.from(info));
                session.setAttribute(LINK_OK,
                        "Cuenta de " + info.getProvider() + " vinculada correctamente.");
            } catch (IllegalStateException e) {
                session.setAttribute(LINK_ERROR, e.getMessage());
            }
            // Devolvemos la sesión al usuario local (ahora mismo tiene la del proveedor)
            signIn.signIn(owner.getEmail(), req, res);
            res.sendRedirect(req.getContextPath() + "/accounts");
            return;
        }

        // Busca al usuario: identidad ya vinculada o email verificado
        Optional<User> user;
        try {
            user = accounts.resolveUser(info);
        } catch (IllegalStateException e) {
            failure.onAuthenticationFailure(req, res,
                    new OAuth2AuthenticationException(new OAuth2Error("link_conflict"), e.getMessage()));
            return;
        }

        // Caso C: cuenta desconocida -> completar el registro
        if (user.isEmpty()) {
            signIn.signOut(req);
            session.setAttribute(RegistrationController.PENDING_REGISTRATION,
                    PendingOAuth2Registration.from(info));
            res.sendRedirect(req.getContextPath() + "/register/oauth2");
            return;
        }

        // Usuario deshabilitado
        if (!user.get().isEnabled()) {
            failure.onAuthenticationFailure(req, res,
                    new OAuth2AuthenticationException(new OAuth2Error("user_disabled")));
            return;
        }

        // Caso B: login normal como el usuario local, con sus roles
        signIn.signIn(user.get().getEmail(), req, res);
        res.sendRedirect(req.getContextPath() + "/");
    }
}
