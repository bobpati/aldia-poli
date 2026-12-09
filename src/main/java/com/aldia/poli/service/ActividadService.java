package com.aldia.poli.service;

import com.aldia.poli.dto.ActividadDto;
import com.aldia.poli.model.ActividadEvaluativa;
import com.aldia.poli.model.Estudiante;
import com.aldia.poli.model.Materia;
import com.aldia.poli.model.Parcial;
import com.aldia.poli.model.Quiz;
import com.aldia.poli.model.Taller;
import com.aldia.poli.observer.RendimientoObserver;
import com.aldia.poli.repository.ActividadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class ActividadService {
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final ActividadRepository repository;
    private final MateriaService materiaService;
    private final CalculoService calculoService;
    private final NotificacionService notificacionService;

    public ActividadService(ActividadRepository repository, MateriaService materiaService,
                            CalculoService calculoService, NotificacionService notificacionService) {
        this.repository = repository;
        this.materiaService = materiaService;
        this.calculoService = calculoService;
        this.notificacionService = notificacionService;
    }

    public ActividadEvaluativa obtenerPropia(Long id, String correo) {
        return repository.findByIdAndMateriaSemestreEstudianteCorreo(id, correo)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    private ActividadEvaluativa bloquearParaModificar(Long id, String correo) {
        Long materiaId = repository.buscarMateriaPropia(id, correo)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        materiaService.bloquearParaModificar(materiaId, correo);
        return obtenerPropia(id, correo);
    }

    @Transactional
    public ActividadEvaluativa crear(Long materiaId, ActividadDto dto, String correo) {
        Materia materia = materiaService.bloquearParaModificar(materiaId, correo);
        validar(dto, materia, null);
        ActividadEvaluativa actividad = switch (dto.getTipo()) {
            case PARCIAL -> new Parcial();
            case QUIZ -> new Quiz();
            case TALLER -> new Taller();
        };
        aplicarDatos(actividad, dto);
        materia.agregarActividad(actividad);
        return repository.save(actividad);
    }

    @Transactional
    public Long editar(Long id, ActividadDto dto, String correo) {
        ActividadEvaluativa actividad = bloquearParaModificar(id, correo);
        Materia materia = actividad.getMateria();
        validar(dto, materia, id);
        if (!actividad.getFechaEntrega().equals(dto.getFechaEntrega())) {
            notificacionService.eliminarRecordatorios(id);
        }
        aplicarDatos(actividad, dto);
        Long materiaId = materia.getId();
        if (actividad.getTipo() != dto.getTipo()) {
            // The discriminator is immutable in JPA. Update in place to keep the grade and activity ID.
            repository.actualizarTipo(id, dto.getTipo().name());
        }
        return materiaId;
    }

    private void validar(ActividadDto dto, Materia materia, Long idEditado) {
        BigDecimal disponibles = CIEN.subtract(calculoService.resumirMateria(materia).configurado());
        if (idEditado != null) {
            disponibles = disponibles.add(materia.getActividades().stream()
                .filter(a -> a.getId().equals(idEditado))
                .map(a -> BigDecimal.valueOf(a.getPorcentaje()))
                .findFirst().orElseThrow());
        }
        if (dto.getPorcentaje().compareTo(disponibles) > 0) {
            throw new IllegalArgumentException("Porcentaje disponible: " + disponibles.stripTrailingZeros().toPlainString() + "%.");
        }
        LocalDate fecha = dto.getFechaEntrega();
        if (fecha.isBefore(materia.getSemestre().getFechaInicio()) || fecha.isAfter(materia.getSemestre().getFechaFin())) {
            throw new IllegalArgumentException("La fecha de entrega debe estar dentro del semestre.");
        }
    }

    private void aplicarDatos(ActividadEvaluativa actividad, ActividadDto dto) {
        actividad.setNombre(dto.getNombre().strip());
        actividad.setPorcentaje(dto.getPorcentaje().doubleValue());
        actividad.setFechaEntrega(dto.getFechaEntrega());
    }

    @Transactional
    public Long registrarCalificacion(Long actividadId, double valor, String observacion, String correo) {
        ActividadEvaluativa actividad = bloquearParaModificar(actividadId, correo);
        Estudiante estudiante = actividad.getMateria().getSemestre().getEstudiante();
        RendimientoObserver observer = new RendimientoObserver(estudiante, actividad, calculoService, notificacionService);
        actividad.agregarObserver(observer);
        try {
            actividad.registrarCalificacion(valor, observacion);
        } finally {
            actividad.eliminarObserver(observer);
        }
        return actividad.getMateria().getId();
    }

    @Transactional
    public Long eliminar(Long id, String correo) {
        ActividadEvaluativa actividad = bloquearParaModificar(id, correo);
        Long materiaId = actividad.getMateria().getId();
        repository.delete(actividad);
        return materiaId;
    }

    public List<ActividadEvaluativa> proximas(String correo, int dias) {
        LocalDate hoy = LocalDate.now();
        return repository.findByMateriaSemestreEstudianteCorreoAndFechaEntregaBetweenOrderByFechaEntregaAsc(correo, hoy, hoy.plusDays(dias));
    }
}
