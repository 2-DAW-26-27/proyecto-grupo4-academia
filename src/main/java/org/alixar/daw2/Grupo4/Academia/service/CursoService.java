
package org.alixar.daw2.Grupo4.Academia.service;

import org.alixar.daw2.Grupo4.Academia.entities.Curso;
import org.alixar.daw2.Grupo4.Academia.entities.Profesor;
import org.alixar.daw2.Grupo4.Academia.repository.CursoRepository;
import org.alixar.daw2.Grupo4.Academia.repository.ProfesorRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;
    private final ProfesorRepository profesorRepository;

    public CursoService(CursoRepository cursoRepository,
                        ProfesorRepository profesorRepository) {
        this.cursoRepository = cursoRepository;
        this.profesorRepository = profesorRepository;
    }

    public List<Curso> listarTodos() {
        return cursoRepository.findAll();
    }

    public Curso buscarPorId(Long id) {
        return cursoRepository.findById(id).orElse(null);
    }

    public Curso guardar(Curso curso) {
        return cursoRepository.save(curso);
    }

    public void eliminar(Long id) {
        Curso curso = buscarPorId(id);

        if (curso != null) {
            List<Profesor> profesores = profesorRepository.findAll();

            for (Profesor profesor : profesores) {
                profesor.getCursos().removeIf(c -> c.getId().equals(id));
            }

            profesorRepository.saveAll(profesores);
            cursoRepository.delete(curso);
        }
    }

    public boolean existeNombre(String nombre) {
        return cursoRepository.existsCursoByNombre(nombre);
    }

    public boolean existeNombreDeOtroCurso(String nombre, Long id) {
        return cursoRepository.existsCursoByNombreAndNotId(nombre, id);
    }

    public Page<Curso> buscarPaginado(String filtro, Pageable pageable) {
        String texto = filtro == null ? "" : filtro.trim();

        if (texto.isEmpty()) {
            return cursoRepository.findAll(pageable);
        }

        return cursoRepository.buscarPorNombreODescripcion(texto, pageable);
    }
}
