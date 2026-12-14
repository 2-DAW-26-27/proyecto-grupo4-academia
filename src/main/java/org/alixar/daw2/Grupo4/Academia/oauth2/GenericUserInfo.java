package org.alixar.daw2.Grupo4.Academia.oauth2;

import java.util.Map;

public class GenericUserInfo extends OAuth2UserInfo {
    private final String provider;
    public GenericUserInfo(String provider, Map<String, Object> a) { super(a); this.provider = provider; }
    public String getProvider() { return provider; }
    public String getId() { return str("sub") != null ? str("sub") : str("id"); }
    public String getUsername() { return str("preferred_username") != null ? str("preferred_username") : getEmail(); }
    public String getEmail() { return str("email"); }
    public boolean isEmailVerified() { return false; }
    public String getName() { return str("name"); }
    public String getAvatarUrl() { return str("picture"); }
}
