package com.aldia.poli.repository;
import com.aldia.poli.model.Materia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
public interface MateriaRepository extends JpaRepository<Materia, Long> {
    List<Materia> findBySemestreEstudianteCorreo(String correo);
    Optional<Materia> findByIdAndSemestreEstudianteCorreo(Long id, String correo);
    boolean existsBySemestreIdAndCodigoIgnoreCase(Long semestreId, String codigo);
    boolean existsBySemestreIdAndCodigoIgnoreCaseAndIdNot(Long semestreId, String codigo, Long id);

    @Query("select m.semestre.id from Materia m where m.id = :id and m.semestre.estudiante.correo = :correo")
    Optional<Long> buscarSemestrePropio(Long id, String correo);
}
