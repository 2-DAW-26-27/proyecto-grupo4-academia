package org.alixar.daw2.Grupo4.Academia.controllers;

import org.alixar.daw2.Grupo4.Academia.oauth2.OAuth2ProviderCatalog;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;
import java.util.List;

@ControllerAdvice
public class GlobalModelAdvice {
    private final OAuth2ProviderCatalog catalog;
    public GlobalModelAdvice(OAuth2ProviderCatalog catalog) {
        this.catalog = catalog;
    }

    @ModelAttribute("proveedores")
    public List<OAuth2ProviderCatalog.Provider> proveedores() {
        return catalog.getProviders();
    }

    @ModelAttribute("usuarioActual")
    public String usuarioActual(Principal principal) {
        return principal == null ? null : principal.getName();
    }
}