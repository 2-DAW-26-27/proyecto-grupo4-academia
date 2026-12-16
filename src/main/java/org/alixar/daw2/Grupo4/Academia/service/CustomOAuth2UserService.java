package org.alixar.daw2.Grupo4.Academia.service;

import java.util.HashSet;
import java.util.Set;

import org.alixar.daw2.Grupo4.Academia.entities.User;
import org.alixar.daw2.Grupo4.Academia.oauth2.OAuth2UserInfo;
import org.alixar.daw2.Grupo4.Academia.oauth2.OAuth2UserInfoFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

/**
 * Servicio para proveedores OAuth2 "puros" (sin OpenID Connect), como Facebook.
 * Para proveedores OIDC (Twitch) Spring usa CustomOidcUserService.
 */
@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private static final Logger log = LoggerFactory.getLogger(CustomOAuth2UserService.class);

    private final OAuth2UserSyncService sync;

    public CustomOAuth2UserService(OAuth2UserSyncService sync) {
        this.sync = sync;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User principal = super.loadUser(request);
        OAuth2UserInfo info = OAuth2UserInfoFactory.from(
                request.getClientRegistration().getRegistrationId(), principal);

        User user;
        try {
            user = sync.syncUser(info);
        } catch (OAuth2AuthenticationException e) {
            throw e; // ya es un error controlado (sin email, usuario deshabilitado...)
        } catch (RuntimeException e) {
            // Error inesperado (BD, restricciones...): lo dejamos en el log y volvemos al login
            log.error("Error al sincronizar el usuario OAuth2 ({})", info.getProvider(), e);
            throw new OAuth2AuthenticationException(new OAuth2Error("server_error"), e.getMessage(), e);
        }

        Set<GrantedAuthority> authorities = new HashSet<>(principal.getAuthorities());
        user.getRoles().forEach(role -> authorities.add(new SimpleGrantedAuthority(role.getName())));

        // El nombre de la sesión será el email (syncUser garantiza que existe)
        return new DefaultOAuth2User(authorities, principal.getAttributes(), "email");
    }
}