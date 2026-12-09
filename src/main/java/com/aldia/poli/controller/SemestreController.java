package com.aldia.poli.controller;

import com.aldia.poli.model.Semestre;
import com.aldia.poli.service.CalculoService;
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

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/semestres")
public class SemestreController {
    private final SemestreService service;

    private final CalculoService calculoService;

    public SemestreController(SemestreService service, CalculoService calculoService) {
        this.service = service;
        this.calculoService = calculoService;
    }

    @InitBinder("semestre")
    void limitarCampos(WebDataBinder binder) {
        binder.setAllowedFields("periodo", "fechaInicio", "fechaFin", "estado");
    }

    @GetMapping
    public String listar(Principal principal, Model model) {
        model.addAttribute("semestres", service.listar(principal.getName()));
        return "semestres/lista";
    }

    @GetMapping("/historial")
    public String historial(Principal principal, Model model) {
        var semestres = service.listarHistorial(principal.getName());
        Map<Long, CalculoService.ResumenSemestre> resumenes = new LinkedHashMap<>();
        semestres.forEach(semestre -> resumenes.put(semestre.getId(), calculoService.resumirSemestre(semestre)));
        model.addAttribute("semestres", semestres);
        model.addAttribute("resumenes", resumenes);
        return "semestres/historial";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Principal principal, Model model) {
        Semestre semestre = service.obtenerPropio(id, principal.getName());
        model.addAttribute("semestre", semestre);
        model.addAttribute("resumen", calculoService.resumirSemestre(semestre));
        return "semestres/detalle";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("semestre", new Semestre());
        return "semestres/form";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute Semestre semestre, BindingResult errors, Principal principal,
                          Model model) {
        if (errors.hasErrors()) {
            return "semestres/form";
        }
        try {
            service.guardar(semestre, principal.getName());
        } catch (IllegalArgumentException error) {
            model.addAttribute("error", error.getMessage());
            return "semestres/form";
        }
        return "redirect:/semestres";
    }

    @PostMapping("/{id}/finalizar")
    public String finalizar(@PathVariable Long id, Principal principal) {
        service.finalizar(id, principal.getName());
        return "redirect:/semestres";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean confirmar,
                           Principal principal, RedirectAttributes redirect) {
        if (confirmar) {
            service.eliminar(id, principal.getName());
        } else {
            redirect.addFlashAttribute("error", "Confirma la eliminación del semestre y sus datos.");
        }
        return "redirect:/semestres";
    }
}
