package org.alixar.daw2.Grupo4.Academia.repository;

import java.util.Optional;

import org.alixar.daw2.Grupo4.Academia.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}