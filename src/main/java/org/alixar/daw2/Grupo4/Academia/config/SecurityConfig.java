package org.alixar.daw2.Grupo4.Academia.config;

import org.alixar.daw2.Grupo4.Academia.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Seguridad de la aplicación: login con email y contraseña contra la base de datos.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    private static final String TWITCH_CLAIMS =
            "{\"id_token\":{\"email\":null,\"email_verified\":null,\"preferred_username\":null,\"picture\":null},"
                    + "\"userinfo\":{\"email\":null,\"email_verified\":null,\"preferred_username\":null,\"picture\":null}}";
    /**
     * Reglas de acceso, formulario de login y logout.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Públicas: la página de login, la de error y los recursos estáticos (CSS...)
                        .requestMatchers("/login", "/error", "/css/**", "/js/**", "/images/**").permitAll()
                        // Todo lo demás exige estar autenticado
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")                 // nuestra pantalla de login (LoginController)
                        .usernameParameter("email")          // el campo del formulario se llama "email"
                        .passwordParameter("password")
                        .defaultSuccessUrl("/", false)       // tras el login va a la página que quería o al inicio
                        .failureUrl("/login?error")          // credenciales incorrectas
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")                // se llama por POST (con token CSRF)
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                );

        return http.build();
    }

    /**
     * Proveedor que valida las credenciales: busca al usuario con CustomUserDetailsService
     * y compara la contraseña escrita con el hash BCrypt guardado en la base de datos.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * Cifrador de contraseñas (BCrypt).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
