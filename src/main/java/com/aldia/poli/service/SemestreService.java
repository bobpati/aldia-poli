package com.aldia.poli.service;

import com.aldia.poli.model.EstadoSemestre;
import com.aldia.poli.model.Semestre;
import com.aldia.poli.repository.SemestreRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class SemestreService {
    private final SemestreRepository repository;
    private final UsuarioService usuarioService;

    public SemestreService(SemestreRepository repository, UsuarioService usuarioService) {
        this.repository = repository;
        this.usuarioService = usuarioService;
    }

    public List<Semestre> listar(String correo) {
        return repository.findByEstudianteCorreoOrderByFechaInicioDesc(correo);
    }

    public List<Semestre> listarHistorial(String correo) {
        return repository.findByEstudianteCorreoAndEstadoOrderByPeriodoDescFechaInicioDesc(correo, EstadoSemestre.FINALIZADO);
    }

    public Semestre obtenerPropio(Long id, String correo) {
        return repository.findByIdAndEstudianteCorreo(id, correo)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    // Serialize changes to the academic structure and its transition to read-only.
    Semestre bloquearEditable(Long id, String correo) {
        Semestre semestre = repository.bloquearPropio(id, correo)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        if (semestre.getEstado() == EstadoSemestre.FINALIZADO) {
            throw new ResponseStatusException(CONFLICT, "El semestre está finalizado.");
        }
        return semestre;
    }

    @Transactional
    public Semestre guardar(Semestre semestre, String correo) {
        String periodo = semestre.getPeriodo().strip();
        if (!periodo.matches("[1-9][0-9]{3}-[12]")) {
            throw new IllegalArgumentException("Usa el formato AAAA-1 o AAAA-2 para el periodo.");
        }
        if (semestre.getFechaFin().isBefore(semestre.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la de inicio.");
        }
        if (semestre.getEstado() == EstadoSemestre.FINALIZADO) {
            if (!semestre.getFechaFin().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Para registrar un semestre finalizado, su fecha de fin debe haber pasado.");
            }
        } else {
            semestre.setEstado(EstadoSemestre.EN_CURSO);
        }
        if (repository.existsByEstudianteCorreoAndPeriodo(correo, periodo)) {
            throw new IllegalArgumentException("Ya registraste ese periodo.");
        }

        semestre.setPeriodo(periodo);
        semestre.setEstudiante(usuarioService.porCorreo(correo));
        try {
            return repository.saveAndFlush(semestre);
        } catch (DataIntegrityViolationException error) {
            if (error.getMostSpecificCause() instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                throw new IllegalArgumentException("Ya registraste ese periodo.", error);
            }
            throw error;
        }
    }

    @Transactional
    public void finalizar(Long id, String correo) {
        bloquearEditable(id, correo).setEstado(EstadoSemestre.FINALIZADO);
    }

    @Transactional
    public void eliminar(Long id, String correo) {
        repository.delete(bloquearEditable(id, correo));
    }
}
