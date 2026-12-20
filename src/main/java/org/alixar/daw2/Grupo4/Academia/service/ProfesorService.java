
package org.alixar.daw2.Grupo4.Academia.service;

import org.alixar.daw2.Grupo4.Academia.entities.Profesor;
import org.alixar.daw2.Grupo4.Academia.repository.ProfesorRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public class ProfesorService {

    private final ProfesorRepository profesorRepository;

    public ProfesorService(ProfesorRepository profesorRepository) {
        this.profesorRepository = profesorRepository;
    }

    public List<Profesor> listarTodos() {
        return profesorRepository.findAll();
    }

    public Profesor buscarPorId(Long id) {
        return profesorRepository.findById(id).orElse(null);
    }

    public Profesor guardar(Profesor profesor) {
        return profesorRepository.save(profesor);
    }

    public void eliminar(Long id) {
        Profesor profesor = buscarPorId(id);

        if (profesor != null) {
            profesor.getCursos().clear();
            profesorRepository.save(profesor);
            profesorRepository.delete(profesor);
        }
    }

    public boolean existeEmail(String email) {
        return profesorRepository.existsProfesorByEmail(email);
    }

    public boolean existeEmailDeOtroProfesor(String email, Long id) {
        return profesorRepository.existsProfesorByEmailAndNotId(email, id);
    }

    public Page<Profesor> buscarPaginado(String filtro, Pageable pageable) {
        String texto = filtro == null ? "" : filtro.trim();

        if (texto.isEmpty()) {
            return profesorRepository.findAll(pageable);
        }

        return profesorRepository.buscarPorDatos(texto, pageable);
    }
}
