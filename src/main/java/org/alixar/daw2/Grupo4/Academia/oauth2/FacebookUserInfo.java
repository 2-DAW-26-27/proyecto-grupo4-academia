package org.alixar.daw2.Grupo4.Academia.oauth2;

import java.util.Map;

public class FacebookUserInfo extends OAuth2UserInfo {

    public FacebookUserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getProvider() {
        return "facebook";
    }

    @Override
    public String getId() {
        return str("id");
    }

    @Override
    public String getUsername() {
        return getEmail() != null ? getEmail() : getId();
    }

    @Override
    public String getEmail() {
        return str("email");
    }

    @Override
    public boolean isEmailVerified() {
        return false;
    }

    @Override
    public String getName() {
        return str("name");
    }

    @Override
    public String getAvatarUrl() {
        Object pictureValue = attributes.get("picture");
        if (!(pictureValue instanceof Map<?, ?> picture)) {
            return null;
        }

        Object dataValue = picture.get("data");
        if (!(dataValue instanceof Map<?, ?> data)) {
            return null;
        }

        Object url = data.get("url");
        return url == null ? null : url.toString();
    }
}