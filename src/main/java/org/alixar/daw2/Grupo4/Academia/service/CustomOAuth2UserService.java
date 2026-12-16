package org.alixar.daw2.Grupo4.Academia.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.alixar.daw2.Grupo4.Academia.entities.Role;
import org.alixar.daw2.Grupo4.Academia.entities.User;
import org.alixar.daw2.Grupo4.Academia.entities.UserIdentity;
import org.alixar.daw2.Grupo4.Academia.oauth2.OAuth2UserInfo;
import org.alixar.daw2.Grupo4.Academia.oauth2.OAuth2UserInfoFactory;
import org.alixar.daw2.Grupo4.Academia.repository.RoleRepository;
import org.alixar.daw2.Grupo4.Academia.repository.UserIdentityRepository;
import org.alixar.daw2.Grupo4.Academia.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository users;
    private final UserIdentityRepository identities;
    private final RoleRepository roles;

    public CustomOAuth2UserService(
            UserRepository users,
            UserIdentityRepository identities,
            RoleRepository roles) {
        this.users = users;
        this.identities = identities;
        this.roles = roles;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest request)
            throws OAuth2AuthenticationException {

        OAuth2User principal = super.loadUser(request);
        OAuth2UserInfo info = OAuth2UserInfoFactory.from(
                request.getClientRegistration().getRegistrationId(),
                principal);

        if (info.getId() == null || info.getId().isBlank()
                || info.getEmail() == null || info.getEmail().isBlank()) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("invalid_user_info"),
                    "Facebook no ha devuelto identificador o correo. Revisa el permiso email.");
        }

        String email = info.getEmail().trim().toLowerCase();
        LocalDateTime now = LocalDateTime.now();

        UserIdentity identity = identities
                .findByProviderAndProviderUserId(info.getProvider(), info.getId())
                .orElse(null);

        User user;
        if (identity != null) {
            user = identity.getUser();
        } else {
            user = users.findByEmail(email)
                    .orElseGet(() -> createUser(info, email));

            identity = new UserIdentity();
            identity.setProvider(info.getProvider());
            identity.setProviderUserId(info.getId());
            identity.setLinkedAt(now);
            identity.setUser(user);
        }

        if (!user.isEnabled()) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("user_disabled"),
                    "La cuenta está deshabilitada.");
        }

        identity.setProviderUsername(info.getUsername());
        identity.setEmail(email);
        identity.setAvatarUrl(info.getAvatarUrl());
        identity.setLastLoginAt(now);
        identities.save(identity);

        Set<GrantedAuthority> authorities =
                new HashSet<>(principal.getAuthorities());
        user.getRoles().forEach(role ->
                authorities.add(new SimpleGrantedAuthority(role.getName())));

        String nameAttribute = request.getClientRegistration()
                .getProviderDetails()
                .getUserInfoEndpoint()
                .getUserNameAttributeName();

        return new DefaultOAuth2User(
                authorities,
                principal.getAttributes(),
                nameAttribute);
    }

    private User createUser(OAuth2UserInfo info, String email) {
        User user = new User();
        user.setEmail(email);
        user.setEnabled(true);

        String name = info.getName();
        if (name == null || name.isBlank()) {
            name = email.substring(0, email.indexOf('@'));
        }

        String[] parts = name.trim().split("\\s+", 2);
        user.setFirstName(parts[0]);
        user.setLastName(parts.length > 1 ? parts[1] : parts[0]);

        Role role = roles.findByName("ROLE_USER")
                .orElseThrow(() ->
                        new IllegalStateException("No existe el rol ROLE_USER."));
        user.getRoles().add(role);

        return users.save(user);
    }
}