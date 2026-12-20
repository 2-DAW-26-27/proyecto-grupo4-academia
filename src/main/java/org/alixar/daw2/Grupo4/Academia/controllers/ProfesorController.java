
package org.alixar.daw2.Grupo4.Academia.controllers;

import org.alixar.daw2.Grupo4.Academia.entities.Curso;
import org.alixar.daw2.Grupo4.Academia.entities.Profesor;
import org.alixar.daw2.Grupo4.Academia.service.FileStorageService;
import org.alixar.daw2.Grupo4.Academia.service.CursoService;
import org.alixar.daw2.Grupo4.Academia.service.ProfesorService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.HashSet;
import java.util.List;

@Controller
@RequestMapping("/profesores")
public class ProfesorController {

    private final ProfesorService profesorService;
    private final CursoService cursoService;
    private final FileStorageService fileStorageService;

    public ProfesorController(ProfesorService profesorService,
                              CursoService cursoService,
                              FileStorageService fileStorageService) {
        this.profesorService = profesorService;
        this.cursoService = cursoService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    @GetMapping
    public String listar(
            @RequestParam(defaultValue = "") String buscar,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano,
            @RequestParam(defaultValue = "nombre") String ordenarPor,
            @RequestParam(defaultValue = "asc") String direccion,
            Model model) {

        List<String> camposOrdenables =
                List.of("nombre", "apellidos", "email", "telefono", "especialidad");

        if (!camposOrdenables.contains(ordenarPor)) {
            ordenarPor = "nombre";
        }

        pagina = Math.max(pagina, 0);
        tamano = (tamano == 20 || tamano == 50) ? tamano : 10;

        Sort.Direction sentido = "desc".equalsIgnoreCase(direccion)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Page<Profesor> resultado = profesorService.buscarPaginado(
                buscar,
                PageRequest.of(pagina, tamano, Sort.by(sentido, ordenarPor)));

        model.addAttribute("profesores", resultado.getContent());
        model.addAttribute("paginaProfesores", resultado);
        model.addAttribute("buscar", buscar);
        model.addAttribute("tamano", tamano);
        model.addAttribute("ordenarPor", ordenarPor);
        model.addAttribute("direccion", direccion);

        return "profesores/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("profesor", new Profesor());
        model.addAttribute("cursos", cursoService.listarTodos());
        return "profesores/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Profesor profesor = profesorService.buscarPorId(id);

        if (profesor == null) {
            return "redirect:/profesores";
        }

        model.addAttribute("profesor", profesor);
        model.addAttribute("cursos", cursoService.listarTodos());

        return "profesores/formulario";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("profesor") Profesor profesor,
                          BindingResult resultado,
                          @RequestParam(value = "cursoIds", required = false)
                          List<Long> cursoIds,
                          @RequestParam(value = "archivoFoto", required = false)
                          MultipartFile archivoFoto,
                          Model model,
                          RedirectAttributes redirectAttributes) {

        if (profesor.getId() == null) {
            if (profesorService.existeEmail(profesor.getEmail())) {
                resultado.rejectValue("email", "duplicado",
                        "Ya existe un profesor con ese email.");
            }
        } else {
            if (profesorService.existeEmailDeOtroProfesor(
                    profesor.getEmail(), profesor.getId())) {
                resultado.rejectValue("email", "duplicado",
                        "Ese email ya pertenece a otro profesor.");
            }
        }

        profesor.setCursos(new HashSet<>());

        if (cursoIds != null) {
            for (Long idCurso : cursoIds) {
                Curso curso = cursoService.buscarPorId(idCurso);
                if (curso != null) {
                    profesor.getCursos().add(curso);
                }
            }
        }

        if (resultado.hasErrors()) {
            model.addAttribute("cursos", cursoService.listarTodos());
            return "profesores/formulario";
        }

        if (archivoFoto != null && !archivoFoto.isEmpty()) {
            try {
                String ruta = fileStorageService.guardarImagen(archivoFoto, "profesores");
                profesor.setFotografia("/uploads/" + ruta.replace("\\", "/"));
            } catch (IllegalArgumentException | IllegalStateException e) {
                resultado.reject("error.fotografia", e.getMessage());
                model.addAttribute("cursos", cursoService.listarTodos());
                return "profesores/formulario";
            }
        }

        profesorService.guardar(profesor);

        redirectAttributes.addFlashAttribute("mensaje",
                "Profesor guardado correctamente.");

        return "redirect:/profesores";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes redirectAttributes) {

        profesorService.eliminar(id);

        redirectAttributes.addFlashAttribute("mensaje",
                "Profesor eliminado correctamente.");

        return "redirect:/profesores";
    }
}
