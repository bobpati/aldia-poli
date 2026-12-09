package com.aldia.poli.controller;

import com.aldia.poli.dto.ActividadDto;
import com.aldia.poli.dto.CalificacionDto;
import com.aldia.poli.model.ActividadEvaluativa;
import com.aldia.poli.model.EstadoSemestre;
import com.aldia.poli.model.Materia;
import com.aldia.poli.model.TipoActividad;
import com.aldia.poli.service.ActividadService;
import com.aldia.poli.service.MateriaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;

import static org.springframework.http.HttpStatus.CONFLICT;

@Controller
@RequestMapping("/actividades")
public class ActividadController {
    private final ActividadService service;
    private final MateriaService materiaService;

    public ActividadController(ActividadService service, MateriaService materiaService) {
        this.service = service;
        this.materiaService = materiaService;
    }

    @GetMapping("/nueva")
    public String nueva(@RequestParam Long materiaId, Principal principal, Model model) {
        model.addAttribute("actividad", new ActividadDto());
        return formulario(materiaService.obtenerPropia(materiaId, principal.getName()), null, model);
    }

    @PostMapping
    public String crear(@RequestParam Long materiaId, @Valid @ModelAttribute("actividad") ActividadDto dto,
                        BindingResult errors, Principal principal, Model model) {
        if (!errors.hasErrors()) {
            try {
                service.crear(materiaId, dto, principal.getName());
                return "redirect:/materias/" + materiaId;
            } catch (IllegalArgumentException error) {
                model.addAttribute("error", error.getMessage());
            }
        }
        return formulario(materiaService.obtenerPropia(materiaId, principal.getName()), null, model);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Principal principal, Model model) {
        ActividadEvaluativa actividad = service.obtenerPropia(id, principal.getName());
        ActividadDto dto = new ActividadDto();
        dto.setNombre(actividad.getNombre());
        dto.setTipo(actividad.getTipo());
        dto.setPorcentaje(BigDecimal.valueOf(actividad.getPorcentaje()));
        dto.setFechaEntrega(actividad.getFechaEntrega());
        model.addAttribute("actividad", dto);
        return formulario(actividad.getMateria(), id, model);
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("actividad") ActividadDto dto,
                             BindingResult errors, Principal principal, Model model) {
        if (!errors.hasErrors()) {
            try {
                return "redirect:/materias/" + service.editar(id, dto, principal.getName());
            } catch (IllegalArgumentException error) {
                model.addAttribute("error", error.getMessage());
            }
        }
        return formulario(service.obtenerPropia(id, principal.getName()).getMateria(), id, model);
    }

    private String formulario(Materia materia, Long actividadId, Model model) {
        if (materia.getSemestre().getEstado() == EstadoSemestre.FINALIZADO) {
            throw new ResponseStatusException(CONFLICT, "El semestre está finalizado.");
        }
        model.addAttribute("materia", materia);
        model.addAttribute("actividadId", actividadId);
        model.addAttribute("tipos", TipoActividad.values());
        return "actividades/form";
    }

    @GetMapping("/{id}/calificacion")
    public String formCalificacion(@PathVariable Long id, Principal principal, Model model) {
        ActividadEvaluativa actividad = service.obtenerPropia(id, principal.getName());
        CalificacionDto dto = new CalificacionDto();
        if (actividad.getCalificacion() != null) {
            dto.setValor(BigDecimal.valueOf(actividad.getCalificacion().getValor()));
            dto.setObservacion(actividad.getCalificacion().getObservacion());
        }
        model.addAttribute("calificacion", dto);
        return formularioCalificacion(actividad, model);
    }

    @PostMapping("/{id}/calificacion")
    public String calificar(@PathVariable Long id, @Valid @ModelAttribute("calificacion") CalificacionDto dto,
                            BindingResult errors, Principal principal, Model model, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return formularioCalificacion(service.obtenerPropia(id, principal.getName()), model);
        }
        Long materiaId = service.registrarCalificacion(id, dto.getValor().doubleValue(), dto.getObservacion(), principal.getName());
        redirect.addFlashAttribute("notaRegistrada", dto.getValor());
        return "redirect:/materias/" + materiaId;
    }

    private String formularioCalificacion(ActividadEvaluativa actividad, Model model) {
        if (actividad.getMateria().getSemestre().getEstado() == EstadoSemestre.FINALIZADO) {
            throw new ResponseStatusException(CONFLICT, "El semestre está finalizado.");
        }
        model.addAttribute("actividad", actividad);
        return "actividades/calificacion";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean confirmar,
                           Principal principal, RedirectAttributes redirect) {
        if (confirmar) {
            return "redirect:/materias/" + service.eliminar(id, principal.getName());
        }
        redirect.addFlashAttribute("error", "Confirma la eliminación de la actividad y su nota.");
        return "redirect:/materias/" + service.obtenerPropia(id, principal.getName()).getMateria().getId();
    }
}
