package org.alixar.daw2.Grupo4.Academia.entities;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Usuario que puede iniciar sesión en la aplicación.
 * Se identifica con su email (que hace de "username" para Spring Security)
 * y guarda la contraseña cifrada con BCrypt.
 */
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor
@ToString(exclude = {"roles", "password"}) // ni roles (recursión) ni la contraseña en los logs
@EntityListeners(AuditingEntityListener.class) // rellena createdDate y lastModifiedDate
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Email = nombre de usuario para el login
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato válido")
    @Size(max = 120, message = "El email no puede superar los 120 caracteres")
    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    // Siempre almacenada cifrada (BCrypt), nunca en texto plano
    @NotBlank(message = "La contraseña es obligatoria")
    @Column(name = "password", nullable = false, length = 100)
    private String password;

    // Si es false, Spring Security no deja entrar a este usuario
    @Column(name = "enabled", nullable = false)
    private boolean enabled = true;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 50, message = "El apellido no puede superar los 50 caracteres")
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @CreatedDate
    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;

    @LastModifiedDate
    @Column(name = "last_modified_date")
    private LocalDateTime lastModifiedDate;

    @Column(name = "last_password_change_date")
    private LocalDateTime lastPasswordChangeDate;

    // Relación N:M con Role. EAGER para que los roles se carguen con el usuario al hacer login
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;

    /**
     * Guarda la contraseña (ya cifrada) y anota la fecha del cambio.
     */
    public void setPassword(String password) {
        this.password = password;
        this.lastPasswordChangeDate = LocalDateTime.now();
    }
}
