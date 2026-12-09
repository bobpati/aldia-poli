package com.aldia.poli.controller;

import com.aldia.poli.model.EstadoSemestre;
import com.aldia.poli.model.Materia;
import com.aldia.poli.service.CalculoService;
import com.aldia.poli.service.MateriaService;
import com.aldia.poli.service.SemestreService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.Principal;

import static org.springframework.http.HttpStatus.CONFLICT;

@Controller
@RequestMapping("/materias")
public class MateriaController {
    private final MateriaService service;
    private final SemestreService semestreService;
    private final CalculoService calculoService;

    public MateriaController(MateriaService service, SemestreService semestreService, CalculoService calculoService) {
        this.service = service;
        this.semestreService = semestreService;
        this.calculoService = calculoService;
    }

    @InitBinder("materia")
    void limitarCampos(WebDataBinder binder) {
        binder.setAllowedFields("nombre", "codigo", "creditos");
    }

    @GetMapping
    public String listar(Principal principal, Model model) {
        model.addAttribute("materias", service.listar(principal.getName()));
        model.addAttribute("calculo", calculoService);
        return "materias/lista";
    }

    @GetMapping("/nueva")
    public String nueva(@RequestParam(required = false) Long semestreId, Principal principal, Model model) {
        model.addAttribute("materia", new Materia());
        return formularioNuevo(semestreId, principal, model);
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute Materia materia, BindingResult errors,
                          @RequestParam Long semestreId, Principal principal, Model model) {
        if (!errors.hasErrors()) {
            try {
                Materia guardada = service.guardar(materia, semestreId, principal.getName());
                return "redirect:/materias/" + guardada.getId();
            } catch (IllegalArgumentException error) {
                model.addAttribute("error", error.getMessage());
            }
        }
        return formularioNuevo(semestreId, principal, model);
    }

    private String formularioNuevo(Long semestreId, Principal principal, Model model) {
        model.addAttribute("semestreId", semestreId);
        model.addAttribute("semestres", semestreService.listar(principal.getName()).stream()
            .filter(s -> s.getEstado() != EstadoSemestre.FINALIZADO)
            .toList());
        return "materias/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Principal principal, Model model) {
        Materia materia = service.obtenerPropia(id, principal.getName());
        if (materia.getSemestre().getEstado() == EstadoSemestre.FINALIZADO) {
            throw new ResponseStatusException(CONFLICT, "El semestre está finalizado.");
        }
        model.addAttribute("materia", materia);
        return formularioEdicion(id, model);
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute Materia materia, BindingResult errors,
                             Principal principal, Model model) {
        if (!errors.hasErrors()) {
            try {
                service.editar(id, materia, principal.getName());
                return "redirect:/materias/" + id;
            } catch (IllegalArgumentException error) {
                model.addAttribute("error", error.getMessage());
            }
        }
        service.obtenerPropia(id, principal.getName());
        return formularioEdicion(id, model);
    }

    private String formularioEdicion(Long id, Model model) {
        model.addAttribute("materiaId", id);
        return "materias/form";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Principal principal, Model model) {
        Materia materia = service.obtenerPropia(id, principal.getName());
        BigDecimal configurado = calculoService.porcentajeConfigurado(materia);
        model.addAttribute("materia", materia);
        model.addAttribute("promedio", calculoService.promedioActual(materia));
        model.addAttribute("acumulado", calculoService.acumulado(materia));
        model.addAttribute("evaluado", calculoService.porcentajeEvaluado(materia));
        model.addAttribute("configurado", configurado);
        model.addAttribute("disponible", BigDecimal.valueOf(100).subtract(configurado));
        model.addAttribute("editable", materia.getSemestre().getEstado() != EstadoSemestre.FINALIZADO);
        return "materias/detalle";
    }

    @GetMapping("/{id}/meta")
    public String meta(@PathVariable Long id, @RequestParam(defaultValue = "3.0") double meta, Principal principal,
                       Model model) {
        Materia materia = service.obtenerPropia(id, principal.getName());
        model.addAttribute("materia", materia);
        model.addAttribute("meta", meta);
        model.addAttribute("necesaria", calculoService.notaNecesaria(materia, meta));
        return "actividades/meta";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean confirmar,
                           Principal principal, RedirectAttributes redirect) {
        if (confirmar) {
            service.eliminar(id, principal.getName());
            return "redirect:/materias";
        }
        redirect.addFlashAttribute("error", "Confirma la eliminación de la materia y sus datos.");
        return "redirect:/materias/" + id;
    }
}
