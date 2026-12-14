package org.alixar.daw2.Grupo4.Academia.oauth2;

import java.util.Map;

public class TwitchUserInfo extends OAuth2UserInfo {
    public TwitchUserInfo(Map<String, Object> a) { super(a); }
    public String getProvider() { return "twitch"; }
    public String getId() { return str("sub"); }                 // id numérico, estable
    public String getUsername() { return str("preferred_username"); }
    public String getEmail() { return str("email"); }
    public boolean isEmailVerified() {
        return getEmail() != null && "true".equalsIgnoreCase(str("email_verified"));
    }
    public String getName() { return str("preferred_username"); }
    public String getAvatarUrl() { return str("picture"); }
}
