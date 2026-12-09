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
        this.repository = repository; this.semestreService = semestreService;
    }
    public List<Materia> listar(String correo) { return repository.findBySemestreEstudianteCorreo(correo); }
    public Materia obtenerPropia(Long id, String correo) {
        return repository.findByIdAndSemestreEstudianteCorreo(id, correo)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }
    @Transactional public Materia guardar(Materia materia, Long semestreId, String correo) {
        Semestre semestre = semestreService.obtenerPropio(semestreId, correo);
        materia.setSemestre(semestre);
        return repository.save(materia);
    }
    @Transactional public void eliminar(Long id, String correo) { repository.delete(obtenerPropia(id, correo)); }
}
