package org.alixar.daw2.Grupo4.Academia.repository;

import java.util.Optional;

import org.alixar.daw2.Grupo4.Academia.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}