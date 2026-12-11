package org.alixar.daw2.Grupo4.Academia.oauth2;

import java.util.Map;

public abstract class OAuth2UserInfo {
    protected final Map<String, Object> attributes;
    protected OAuth2UserInfo(Map<String, Object> attributes) { this.attributes = attributes; }

    public abstract String getProvider();
    public abstract String getId();
    public abstract String getUsername();
    public abstract String getEmail();
    public abstract boolean isEmailVerified();
    public abstract String getName();
    public abstract String getAvatarUrl();

    protected String str(String key) {
        Object v = attributes.get(key);
        return v == null ? null : v.toString();
    }
}
