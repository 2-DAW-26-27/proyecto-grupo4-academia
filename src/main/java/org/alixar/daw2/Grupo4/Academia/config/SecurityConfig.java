package org.alixar.daw2.Grupo4.Academia.config;

import org.alixar.daw2.Grupo4.Academia.oauth2.CustomOAuth2FailureHandler;
import org.alixar.daw2.Grupo4.Academia.service.CustomOAuth2UserService;
import org.alixar.daw2.Grupo4.Academia.service.CustomOidcUserService;
import org.alixar.daw2.Grupo4.Academia.service.CustomUserDetailsService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    // Twitch solo entrega email, nombre y foto en el ID token si se piden con el parámetro "claims"
    private static final String TWITCH_CLAIMS =
            "{\"id_token\":{\"email\":null,\"email_verified\":null,\"preferred_username\":null,\"picture\":null},"
                    + "\"userinfo\":{\"email\":null,\"email_verified\":null,\"preferred_username\":null,\"picture\":null}}";

    private final CustomUserDetailsService userDetailsService;
    private final CustomOAuth2UserService oauth2UserService;
    private final CustomOidcUserService oidcUserService;
    private final CustomOAuth2FailureHandler oauth2FailureHandler;

    public SecurityConfig(
            CustomUserDetailsService userDetailsService,
            CustomOAuth2UserService oauth2UserService,
            CustomOidcUserService oidcUserService,
            CustomOAuth2FailureHandler oauth2FailureHandler) {
        this.userDetailsService = userDetailsService;
        this.oauth2UserService = oauth2UserService;
        this.oidcUserService = oidcUserService;
        this.oauth2FailureHandler = oauth2FailureHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ObjectProvider<ClientRegistrationRepository> registrations) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/login", "/error", "/css/**", "/js/**", "/images/**",
                                "/oauth2/**", "/login/oauth2/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/", false)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                );

        // Solo se activa si hay proveedores configurados en OAUTH2_PROVIDERS del .env
        ClientRegistrationRepository repo = registrations.getIfAvailable();
        if (repo != null) {
            DefaultOAuth2AuthorizationRequestResolver resolver =
                    new DefaultOAuth2AuthorizationRequestResolver(repo, "/oauth2/authorization");

            // Solo para Twitch: añade claims=... a la petición de autorización
            resolver.setAuthorizationRequestCustomizer(builder -> builder.attributes(attrs -> {
                if ("twitch".equals(attrs.get(OAuth2ParameterNames.REGISTRATION_ID))) {
                    builder.additionalParameters(params -> params.put("claims", TWITCH_CLAIMS));
                }
            }));

            http.oauth2Login(oauth -> oauth
                    .loginPage("/login")
                    .authorizationEndpoint(a -> a.authorizationRequestResolver(resolver))
                    .userInfoEndpoint(info -> info
                            .userService(oauth2UserService)       // Facebook (OAuth2 puro)
                            .oidcUserService(oidcUserService))    // Twitch (OpenID Connect)
                    .defaultSuccessUrl("/", false)
                    .failureHandler(oauth2FailureHandler)
            );
        }

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}