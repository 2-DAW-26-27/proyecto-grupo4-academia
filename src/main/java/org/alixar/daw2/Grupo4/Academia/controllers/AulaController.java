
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

@Controller
@RequestMapping("/aulas")
public class AulaController {

    private final AulaService aulaService;

    public AulaController(AulaService aulaService) {
        this.aulaService = aulaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("aulas", aulaService.listarTodos());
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
