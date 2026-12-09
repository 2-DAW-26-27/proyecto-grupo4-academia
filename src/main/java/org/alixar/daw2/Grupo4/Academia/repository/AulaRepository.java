package org.alixar.daw2.Grupo4.Academia.repository;

import org.alixar.daw2.Grupo4.Academia.entities.Aula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AulaRepository extends JpaRepository<Aula, Long> {

    @Query("SELECT COUNT(a) > 0 FROM Aula a WHERE a.nombre = :nombre AND a.id != :id")
    boolean existsAulaByNombreAndNotId(@Param("nombre") String nombre, @Param("id") Long id);

    @Query("SELECT COUNT(a) > 0 FROM Aula a WHERE a.nombre = :nombre")
    boolean existsAulaByNombre(@Param("nombre") String nombre);
}