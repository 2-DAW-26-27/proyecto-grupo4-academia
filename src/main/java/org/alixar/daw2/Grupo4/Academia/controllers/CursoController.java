
package org.alixar.daw2.Grupo4.Academia.controllers;

import org.alixar.daw2.Grupo4.Academia.entities.Aula;
import org.alixar.daw2.Grupo4.Academia.entities.Curso;
import org.alixar.daw2.Grupo4.Academia.service.AulaService;
import org.alixar.daw2.Grupo4.Academia.service.CursoService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.util.List;

@Controller
@RequestMapping("/cursos")
public class CursoController {

    private final CursoService cursoService;
    private final AulaService aulaService;

    public CursoController(CursoService cursoService,
                           AulaService aulaService) {
        this.cursoService = cursoService;
        this.aulaService = aulaService;
    }

    @GetMapping
    public String listar(
            @RequestParam(defaultValue = "") String buscar,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano,
            @RequestParam(defaultValue = "nombre") String ordenarPor,
            @RequestParam(defaultValue = "asc") String direccion,
            Model model) {

        List<String> camposOrdenables =
                List.of("nombre", "duracion", "precio", "fechaInicio");

        if (!camposOrdenables.contains(ordenarPor)) {
            ordenarPor = "nombre";
        }

        pagina = Math.max(pagina, 0);
        tamano = (tamano == 20 || tamano == 50) ? tamano : 10;

        Sort.Direction sentido = "desc".equalsIgnoreCase(direccion)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Page<Curso> resultado = cursoService.buscarPaginado(
                buscar,
                PageRequest.of(pagina, tamano, Sort.by(sentido, ordenarPor)));

        model.addAttribute("cursos", resultado.getContent());
        model.addAttribute("paginaCursos", resultado);
        model.addAttribute("buscar", buscar);
        model.addAttribute("tamano", tamano);
        model.addAttribute("ordenarPor", ordenarPor);
        model.addAttribute("direccion", direccion);

        return "cursos/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("curso", new Curso());
        model.addAttribute("aulas", aulaService.listarTodos());
        return "cursos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Curso curso = cursoService.buscarPorId(id);

        if (curso == null) {
            return "redirect:/cursos";
        }

        model.addAttribute("curso", curso);
        model.addAttribute("aulas", aulaService.listarTodos());

        return "cursos/formulario";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("curso") Curso curso,
                          BindingResult resultado,
                          @RequestParam(value = "aulaId", required = false) Long aulaId,
                          Model model,
                          RedirectAttributes redirectAttributes) {

        Aula aula = aulaId == null ? null : aulaService.buscarPorId(aulaId);

        if (aula == null) {
            resultado.rejectValue("aula", "aula.obligatoria",
                    "Debes seleccionar un aula válida.");
        } else {
            curso.setAula(aula);
        }

        if (curso.getId() == null) {
            if (cursoService.existeNombre(curso.getNombre())) {
                resultado.rejectValue("nombre", "duplicado",
                        "Ya existe un curso con ese nombre.");
            }
        } else {
            if (cursoService.existeNombreDeOtroCurso(
                    curso.getNombre(), curso.getId())) {
                resultado.rejectValue("nombre", "duplicado",
                        "Ese nombre ya pertenece a otro curso.");
            }
        }

        if (curso.getFechaInicio() != null && curso.getFechaFin() != null
                && curso.getFechaFin().isBefore(curso.getFechaInicio())) {
            resultado.rejectValue("fechaFin", "fechas",
                    "La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        if (resultado.hasErrors()) {
            model.addAttribute("aulas", aulaService.listarTodos());
            return "cursos/formulario";
        }

        cursoService.guardar(curso);

        redirectAttributes.addFlashAttribute("mensaje",
                "Curso guardado correctamente.");

        return "redirect:/cursos";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes redirectAttributes) {

        cursoService.eliminar(id);

        redirectAttributes.addFlashAttribute("mensaje",
                "Curso eliminado correctamente.");

        return "redirect:/cursos";
    }
}
