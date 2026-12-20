package org.alixar.daw2.Grupo4.Academia.oauth2;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OAuth2ProviderCatalog {
    public record Provider(String id, String name) {}
    private final List<Provider> providers = new ArrayList<>();

    public OAuth2ProviderCatalog(ObjectProvider<ClientRegistrationRepository> repo) {
        if (repo.getIfAvailable() instanceof InMemoryClientRegistrationRepository mem) {
            mem.forEach(c -> providers.add(new Provider(c.getRegistrationId(), c.getClientName())));
        }
    }
    public List<Provider> getProviders() {
        return providers;
    }
    public boolean contains(String id) {
        return providers.stream().anyMatch(p -> p.id().equals(id));
    }
}
