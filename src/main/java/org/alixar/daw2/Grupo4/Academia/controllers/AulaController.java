
package org.alixar.daw2.Grupo4.Academia.controllers;

import org.alixar.daw2.Grupo4.Academia.entities.Aula;
import org.alixar.daw2.Grupo4.Academia.service.AulaService;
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
@RequestMapping("/aulas")
public class AulaController {

    private final AulaService aulaService;

    public AulaController(AulaService aulaService) {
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
                List.of("nombre", "capacidad", "ubicacion", "recursos");

        if (!camposOrdenables.contains(ordenarPor)) {
            ordenarPor = "nombre";
        }

        pagina = Math.max(pagina, 0);
        tamano = (tamano == 20 || tamano == 50) ? tamano : 10;

        Sort.Direction sentido = "desc".equalsIgnoreCase(direccion)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Page<Aula> resultado = aulaService.buscarPaginado(
                buscar,
                PageRequest.of(pagina, tamano, Sort.by(sentido, ordenarPor)));

        model.addAttribute("aulas", resultado.getContent());
        model.addAttribute("paginaAulas", resultado);
        model.addAttribute("buscar", buscar);
        model.addAttribute("tamano", tamano);
        model.addAttribute("ordenarPor", ordenarPor);
        model.addAttribute("direccion", direccion);

        return "aulas/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("aula", new Aula());
        return "aulas/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Aula aula = aulaService.buscarPorId(id);

        if (aula == null) {
            return "redirect:/aulas";
        }

        model.addAttribute("aula", aula);
        return "aulas/formulario";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("aula") Aula aula,
                          BindingResult resultado,
                          RedirectAttributes redirectAttributes) {

        if (aula.getId() == null) {
            if (aulaService.existeNombre(aula.getNombre())) {
                resultado.rejectValue("nombre", "duplicado",
                        "Ya existe un aula con ese nombre.");
            }
        } else {
            if (aulaService.existeNombreDeOtraAula(
                    aula.getNombre(), aula.getId())) {
                resultado.rejectValue("nombre", "duplicado",
                        "Ese nombre ya pertenece a otra aula.");
            }
        }

        if (resultado.hasErrors()) {
            return "aulas/formulario";
        }

        aulaService.guardar(aula);
        redirectAttributes.addFlashAttribute("mensaje",
                "Aula guardada correctamente.");

        return "redirect:/aulas";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes redirectAttributes) {

        Aula aula = aulaService.buscarPorId(id);

        if (aula != null && !aula.getCursos().isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    "No puedes eliminar un aula que tiene cursos asignados.");
            return "redirect:/aulas";
        }

        aulaService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensaje",
                "Aula eliminada correctamente.");

        return "redirect:/aulas";
    }
}
