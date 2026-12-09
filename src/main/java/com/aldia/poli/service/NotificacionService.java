package com.aldia.poli.service;

import com.aldia.poli.model.ActividadEvaluativa;
import com.aldia.poli.model.EstadoSemestre;
import com.aldia.poli.model.Notificacion;
import com.aldia.poli.model.Persona;
import com.aldia.poli.model.Semestre;
import com.aldia.poli.repository.ActividadRepository;
import com.aldia.poli.repository.NotificacionRepository;
import com.aldia.poli.repository.SemestreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class NotificacionService {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final NotificacionRepository repository;
    private final SemestreRepository semestreRepository;
    private final ActividadRepository actividadRepository;

    public NotificacionService(NotificacionRepository repository, SemestreRepository semestreRepository,
                               ActividadRepository actividadRepository) {
        this.repository = repository;
        this.semestreRepository = semestreRepository;
        this.actividadRepository = actividadRepository;
    }

    @Transactional
    public void enviar(Persona persona, String mensaje, ActividadEvaluativa actividad) {
        guardar(persona, mensaje, actividad, null);
    }

    @Transactional
    public void generarRecordatorio(Long actividadId, LocalDate fecha, int dias) {
        // Use the same semester lock as edits/deletes before checking the current due date.
        Semestre semestre = semestreRepository.bloquearPorActividad(actividadId).orElse(null);
        if (semestre == null || semestre.getEstado() == EstadoSemestre.FINALIZADO) {
            return;
        }
        ActividadEvaluativa actividad = actividadRepository.findById(actividadId).orElse(null);
        if (actividad == null || actividad.getCalificacion() != null || !fecha.equals(actividad.getFechaEntrega())) {
            return;
        }
        int horas = dias * 24;
        String mensajeAnterior = "Recordatorio: % vence en " + horas + " horas.";
        if (repository.existeRecordatorio(actividadId, dias, mensajeAnterior)) {
            return;
        }
        String mensaje = "Recordatorio: %s de %s vence el %s (en %d horas).".formatted(
            actividad.getNombre(), actividad.getMateria().getNombre(), fecha.format(FORMATO_FECHA), horas);
        guardar(semestre.getEstudiante(), mensaje, actividad, dias);
    }

    private void guardar(Persona persona, String mensaje, ActividadEvaluativa actividad, Integer dias) {
        Notificacion notificacion = new Notificacion();
        notificacion.setPersona(persona);
        notificacion.setMensaje(mensaje);
        notificacion.setActividad(actividad);
        notificacion.setDiasRecordatorio(dias);
        repository.save(notificacion);
    }

    public List<Notificacion> listar(String correo) {
        return repository.findTop30ByPersonaCorreoOrderByFechaEnvioDesc(correo);
    }

    public long noLeidas(String correo) {
        return repository.countByPersonaCorreoAndLeidaFalse(correo);
    }

    @Transactional
    public void marcarLeida(Long id, String correo) {
        Notificacion notificacion = repository.findByIdAndPersonaCorreo(id, correo)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        if (notificacion.estado(LocalDate.now()) == Notificacion.Estado.PENDIENTE) {
            notificacion.setLeida(true);
        }
    }

    public void eliminarRecordatorios(Long actividadId) {
        repository.eliminarRecordatorios(actividadId);
    }
}
