
package org.alixar.daw2.Grupo4.Academia.service;

import org.alixar.daw2.Grupo4.Academia.entities.Aula;
import org.alixar.daw2.Grupo4.Academia.repository.AulaRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
public class AulaService {

    private final AulaRepository aulaRepository;

    public AulaService(AulaRepository aulaRepository) {
        this.aulaRepository = aulaRepository;
    }

    public List<Aula> listarTodos() {
        return aulaRepository.findAll();
    }

    public Page<Aula> buscarPaginado(String filtro, Pageable pageable) {
        String texto = filtro == null ? "" : filtro.trim();
        return aulaRepository.buscarPorDatos(texto, pageable);
    }

    public Aula buscarPorId(Long id) {
        return aulaRepository.findById(id).orElse(null);
    }

    public Aula guardar(Aula aula) {
        return aulaRepository.save(aula);
    }

    public void eliminar(Long id) {
        Aula aula = buscarPorId(id);

        if (aula != null && (aula.getCursos() == null || aula.getCursos().isEmpty())) {
            aulaRepository.delete(aula);
        }
    }

    public boolean existeNombre(String nombre) {
        return aulaRepository.existsAulaByNombre(nombre);
    }

    public boolean existeNombreDeOtraAula(String nombre, Long id) {
        return aulaRepository.existsAulaByNombreAndNotId(nombre, id);
    }
}
