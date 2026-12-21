package org.alixar.daw2.Grupo4.Academia.repository;

import org.alixar.daw2.Grupo4.Academia.entities.Aula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AulaRepository extends JpaRepository<Aula, Long> {

    @Query("SELECT COUNT(a) > 0 FROM Aula a WHERE a.nombre = :nombre AND a.id != :id")
    boolean existsAulaByNombreAndNotId(@Param("nombre") String nombre, @Param("id") Long id);

    @Query("SELECT COUNT(a) > 0 FROM Aula a WHERE a.nombre = :nombre")
    boolean existsAulaByNombre(@Param("nombre") String nombre);

    @Query("""
        SELECT a FROM Aula a
        WHERE :filtro = ''
           OR LOWER(a.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))
           OR LOWER(a.ubicacion) LIKE LOWER(CONCAT('%', :filtro, '%'))
           OR LOWER(a.recursos) LIKE LOWER(CONCAT('%', :filtro, '%'))
        """)
    Page<Aula> buscarPorDatos(
            @Param("filtro") String filtro,
            Pageable pageable);
}