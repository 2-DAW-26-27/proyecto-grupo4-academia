package org.alixar.daw2.Grupo4.Academia.service;

import java.util.HashSet;
import java.util.Set;

import org.alixar.daw2.Grupo4.Academia.entities.User;
import org.alixar.daw2.Grupo4.Academia.oauth2.OAuth2UserInfo;
import org.alixar.daw2.Grupo4.Academia.oauth2.OAuth2UserInfoFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

/**
 * Servicio para proveedores OpenID Connect (los que usan scope "openid", como Twitch).
 * Spring usa ESTE servicio y no CustomOAuth2UserService cuando el proveedor es OIDC.
 */
@Service
public class CustomOidcUserService extends OidcUserService {

    private static final Logger log = LoggerFactory.getLogger(CustomOidcUserService.class);

    private final OAuth2UserSyncService sync;

    public CustomOidcUserService(OAuth2UserSyncService sync) {
        this.sync = sync;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {
        // 1) Spring valida el ID token y construye el usuario OIDC con los datos del proveedor
        OidcUser oidcUser = super.loadUser(request);

        // 2) Traducimos sus claims (sub, email, preferred_username...) al formato común
        OAuth2UserInfo info = OAuth2UserInfoFactory.from(
                request.getClientRegistration().getRegistrationId(), oidcUser);

        // 3) Buscamos o creamos el usuario local y guardamos su cuenta externa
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

        // 4) Añadimos los roles locales (ROLE_USER, ROLE_ADMIN...) para que @PreAuthorize funcione
        Set<GrantedAuthority> authorities = new HashSet<>(oidcUser.getAuthorities());
        user.getRoles().forEach(role -> authorities.add(new SimpleGrantedAuthority(role.getName())));

        // El nombre de la sesión será el email
        return new DefaultOidcUser(authorities, oidcUser.getIdToken(), oidcUser.getUserInfo(), "email");
    }
}