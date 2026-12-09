package com.aldia.poli.repository;
import com.aldia.poli.model.ActividadEvaluativa;
import com.aldia.poli.model.EstadoSemestre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
public interface ActividadRepository extends JpaRepository<ActividadEvaluativa, Long> {
    Optional<ActividadEvaluativa> findByIdAndMateriaSemestreEstudianteCorreo(Long id, String correo);

    @Query("select a.materia.id from ActividadEvaluativa a where a.id = :id and a.materia.semestre.estudiante.correo = :correo")
    Optional<Long> buscarMateriaPropia(Long id, String correo);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "update actividad_evaluativa set tipo = :tipo where id = :id", nativeQuery = true)
    void actualizarTipo(Long id, String tipo);

    @Query("""
        select a.id from ActividadEvaluativa a where a.fechaEntrega = :fecha
            and a.calificacion is null and a.materia.semestre.estado <> :estado
        """)
    List<Long> buscarPendientesParaRecordatorio(LocalDate fecha, EstadoSemestre estado);

    List<ActividadEvaluativa> findByMateriaSemestreEstudianteCorreoAndFechaEntregaBetweenOrderByFechaEntregaAsc(String correo, LocalDate desde, LocalDate hasta);
}
