package com.aldia.poli.service;

import com.aldia.poli.dto.RegistroDto;
import com.aldia.poli.model.Estudiante;
import com.aldia.poli.repository.EstudianteRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class UsuarioService {
    private final EstudianteRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(EstudianteRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Estudiante registrar(RegistroDto dto) {
        String correo = dto.getCorreo().toLowerCase(Locale.ROOT);
        if (repository.existsByCorreoIgnoreCase(correo)) {
            throw new IllegalArgumentException("Ya existe una cuenta con ese correo.");
        }
        if (dto.getClave().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Usa una contraseña de hasta 72 bytes.");
        }
        Estudiante e = new Estudiante();
        e.setNombre(dto.getNombre());
        e.setApellido(dto.getApellido());
        e.setCorreo(correo);
        e.setClave(passwordEncoder.encode(dto.getClave()));
        e.setProgramaAcademico(dto.getProgramaAcademico());
        e.setSede(dto.getSede());
        try {
            return repository.saveAndFlush(e);
        } catch (DataIntegrityViolationException error) {
            if (error.getMostSpecificCause() instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) {
                throw new IllegalArgumentException("Ya existe una cuenta con ese correo.", error);
            }
            throw error;
        }
    }

    public Estudiante porCorreo(String correo) {
        return repository.findByCorreo(correo).orElseThrow(() -> new IllegalArgumentException("Estudiante no encontrado"));
    }
}
