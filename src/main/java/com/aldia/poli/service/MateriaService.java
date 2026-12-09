package com.aldia.poli.service;

import com.aldia.poli.model.Materia;
import com.aldia.poli.model.Semestre;
import com.aldia.poli.repository.MateriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class MateriaService {
    private final MateriaRepository repository;
    private final SemestreService semestreService;

    public MateriaService(MateriaRepository repository, SemestreService semestreService) {
        this.repository = repository;
        this.semestreService = semestreService;
    }

    public List<Materia> listar(String correo) {
        return repository.findBySemestreEstudianteCorreo(correo);
    }

    public Materia obtenerPropia(Long id, String correo) {
        return repository.findByIdAndSemestreEstudianteCorreo(id, correo)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    Materia bloquearParaModificar(Long id, String correo) {
        Long semestreId = repository.buscarSemestrePropio(id, correo)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        semestreService.bloquearEditable(semestreId, correo);
        return obtenerPropia(id, correo);
    }

    @Transactional
    public Materia guardar(Materia materia, Long semestreId, String correo) {
        Semestre semestre = semestreService.bloquearEditable(semestreId, correo);
        String codigo = materia.getCodigo().strip();
        if (repository.existsBySemestreIdAndCodigoIgnoreCase(semestreId, codigo)) {
            throw new IllegalArgumentException("Ese código ya existe en el semestre.");
        }
        materia.setNombre(materia.getNombre().strip());
        materia.setCodigo(codigo);
        materia.setSemestre(semestre);
        return repository.save(materia);
    }

    @Transactional
    public void editar(Long id, Materia datos, String correo) {
        Materia materia = bloquearParaModificar(id, correo);
        String codigo = datos.getCodigo().strip();
        if (repository.existsBySemestreIdAndCodigoIgnoreCaseAndIdNot(materia.getSemestre().getId(), codigo, id)) {
            throw new IllegalArgumentException("Ese código ya existe en el semestre.");
        }
        materia.setNombre(datos.getNombre().strip());
        materia.setCodigo(codigo);
        materia.setCreditos(datos.getCreditos());
    }

    @Transactional
    public void eliminar(Long id, String correo) {
        repository.delete(bloquearParaModificar(id, correo));
    }
}
