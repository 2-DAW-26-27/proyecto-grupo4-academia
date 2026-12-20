package org.alixar.daw2.Grupo4.Academia.repository;

import org.alixar.daw2.Grupo4.Academia.entities.Profesor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProfesorRepository extends JpaRepository<Profesor, Long> {

    @Query("SELECT COUNT(p) > 0 FROM Profesor p WHERE p.email = :email AND p.id != :id")
    boolean existsProfesorByEmailAndNotId(@Param("email") String email, @Param("id") Long id);

    @Query("SELECT COUNT(p) > 0 FROM Profesor p WHERE p.email = :email")
    boolean existsProfesorByEmail(@Param("email") String email);

    @Query("""
    SELECT p FROM Profesor p
    WHERE :filtro = ''
       OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))
       OR LOWER(p.apellidos) LIKE LOWER(CONCAT('%', :filtro, '%'))
       OR LOWER(p.email) LIKE LOWER(CONCAT('%', :filtro, '%'))
       OR LOWER(p.telefono) LIKE LOWER(CONCAT('%', :filtro, '%'))
       OR LOWER(p.especialidad) LIKE LOWER(CONCAT('%', :filtro, '%'))
    """)
    Page<Profesor> buscarPorDatos(
            @Param("filtro") String filtro,
            Pageable pageable);
}