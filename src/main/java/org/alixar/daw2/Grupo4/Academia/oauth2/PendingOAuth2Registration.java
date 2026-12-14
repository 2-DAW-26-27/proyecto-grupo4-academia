package org.alixar.daw2.Grupo4.Academia.oauth2;

import java.io.Serializable;

public record PendingOAuth2Registration(String provider, String providerUserId, String username,
                                        String email, boolean emailVerified, String name, String avatarUrl) implements Serializable {
    public static PendingOAuth2Registration from(OAuth2UserInfo i) {
        return new PendingOAuth2Registration(i.getProvider(), i.getId(), i.getUsername(),
                i.getEmail(), i.isEmailVerified(), i.getName(), i.getAvatarUrl());
    }
}
