package org.alixar.daw2.Grupo4.Academia.oauth2;

import org.springframework.security.oauth2.core.user.OAuth2User;

public final class OAuth2UserInfoFactory {
    private OAuth2UserInfoFactory() {}
    public static OAuth2UserInfo from(String registrationId, OAuth2User user) {
        return switch (registrationId.toLowerCase()) {
            case "microsoft" -> new MicrosoftUserInfo(user.getAttributes());
            case "linkedin"  -> new LinkedinUserInfo(user.getAttributes());
            default -> new GenericUserInfo(registrationId, user.getAttributes());
        };
    }
}
