package org.alixar.daw2.Grupo4.Academia.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.alixar.daw2.Grupo4.Academia.entities.Role;
import org.alixar.daw2.Grupo4.Academia.entities.User;
import org.alixar.daw2.Grupo4.Academia.entities.UserIdentity;
import org.alixar.daw2.Grupo4.Academia.oauth2.OAuth2UserInfo;
import org.alixar.daw2.Grupo4.Academia.repository.RoleRepository;
import org.alixar.daw2.Grupo4.Academia.repository.UserIdentityRepository;
import org.alixar.daw2.Grupo4.Academia.repository.UserRepository;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica común a TODOS los proveedores (Facebook, Twitch...): dado el perfil ya normalizado,
 * encuentra o crea el usuario local y guarda/actualiza su cuenta externa (user_identities).
 * La usan CustomOAuth2UserService (Facebook) y CustomOidcUserService (Twitch).
 */
@Service
public class OAuth2UserSyncService {

    private final UserRepository users;
    private final UserIdentityRepository identities;
    private final RoleRepository roles;

    public OAuth2UserSyncService(UserRepository users, UserIdentityRepository identities,
                                 RoleRepository roles) {
        this.users = users;
        this.identities = identities;
        this.roles = roles;
    }

    @Transactional
    public User syncUser(OAuth2UserInfo info) {
        if (isBlank(info.getId()) || isBlank(info.getEmail())) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("invalid_user_info"),
                    "El proveedor no ha devuelto identificador o correo.");
        }

        String email = info.getEmail().trim().toLowerCase();
        LocalDateTime now = LocalDateTime.now();

        // 1) ¿Esta cuenta externa ya está vinculada a algún usuario nuestro?
        UserIdentity identity = identities
                .findByProviderAndProviderUserId(info.getProvider(), info.getId())
                .orElse(null);

        User user;
        if (identity != null) {
            user = identity.getUser();
        } else {
            // 2) Cuenta nueva: ¿existe ya un usuario con ese email?
            Optional<User> existing = users.findByEmail(email);
            if (existing.isPresent()) {
                // Solo se vincula automáticamente si el proveedor garantiza que el email es verificado.
                // Si no (Facebook), se rechaza: así nadie entra en una cuenta ajena con un email que no es suyo.
                if (!info.isEmailVerified()) {
                    throw new OAuth2AuthenticationException(
                            new OAuth2Error("email_in_use"),
                            "Ya existe un usuario con ese email y el proveedor no lo garantiza como verificado.");
                }
                user = existing.get();
            } else {
                user = createUser(info, email);
            }

            identity = new UserIdentity();
            identity.setProvider(info.getProvider());
            identity.setProviderUserId(info.getId());
            identity.setLinkedAt(now);
            identity.setUser(user);
        }

        if (!user.isEnabled()) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("user_disabled"), "La cuenta está deshabilitada.");
        }

        identity.setProviderUsername(info.getUsername());
        identity.setEmail(email);
        identity.setAvatarUrl(info.getAvatarUrl());
        identity.setLastLoginAt(now);
        identities.save(identity);

        return user;
    }

    private User createUser(OAuth2UserInfo info, String email) {
        User user = new User();
        user.setEmail(email);
        user.setEnabled(true);

        String name = info.getName();
        if (isBlank(name)) {
            name = email.substring(0, email.indexOf('@'));
        }
        String[] parts = name.trim().split("\\s+", 2);
        user.setFirstName(parts[0]);
        user.setLastName(parts.length > 1 ? parts[1] : parts[0]);

        Role role = roles.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("No existe el rol ROLE_USER."));
        user.getRoles().add(role);

        return users.save(user);
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
