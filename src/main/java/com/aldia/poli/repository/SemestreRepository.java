package com.aldia.poli.repository;
import com.aldia.poli.model.Semestre;
import com.aldia.poli.model.EstadoSemestre;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
public interface SemestreRepository extends JpaRepository<Semestre, Long> {
    List<Semestre> findByEstudianteCorreoOrderByFechaInicioDesc(String correo);
    Optional<Semestre> findByIdAndEstudianteCorreo(Long id, String correo);
    boolean existsByEstudianteCorreoAndPeriodo(String correo, String periodo);
    List<Semestre> findByEstudianteCorreoAndEstadoOrderByPeriodoDescFechaInicioDesc(String correo, EstadoSemestre estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Semestre s where s.id = :id and s.estudiante.correo = :correo")
    Optional<Semestre> bloquearPropio(Long id, String correo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Semestre s where s.id = (select a.materia.semestre.id from ActividadEvaluativa a where a.id = :actividadId)")
    Optional<Semestre> bloquearPorActividad(Long actividadId);
}
