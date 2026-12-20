package org.alixar.daw2.Grupo4.Academia.repository;

import org.alixar.daw2.Grupo4.Academia.entities.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CursoRepository extends JpaRepository<Curso, Long> {

    @Query("SELECT COUNT(c) > 0 FROM Curso c WHERE c.nombre = :nombre AND c.id != :id")
    boolean existsCursoByNombreAndNotId(@Param("nombre") String nombre, @Param("id") Long id);

    @Query("SELECT COUNT(c) > 0 FROM Curso c WHERE c.nombre = :nombre")
    boolean existsCursoByNombre(@Param("nombre") String nombre);

    @Query("""
    SELECT c FROM Curso c
    WHERE :filtro = ''
       OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))
       OR LOWER(c.descripcion) LIKE LOWER(CONCAT('%', :filtro, '%'))
    """)
    Page<Curso> buscarPorNombreODescripcion(
            @Param("filtro") String filtro,
            Pageable pageable);
}