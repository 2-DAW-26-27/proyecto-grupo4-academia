package org.alixar.daw2.Grupo4.Academia.entities;

import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Rol de un usuario (ROLE_ADMIN, ROLE_MANAGER, ROLE_USER...).
 * El prefijo ROLE_ es la convención de Spring Security.
 */
@Entity
@Table(name = "roles")
@Getter @Setter @NoArgsConstructor
@ToString(exclude = "users") // evita recursión User <-> Role en el toString
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del rol es obligatorio")
    @Size(max = 50, message = "El nombre del rol no puede superar los 50 caracteres")
    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;

    // Lado inverso de la relación N:M (la tabla user_roles la define User)
    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    private Set<User> users;

    public Role(String name) {
        this.name = name;
    }
}
