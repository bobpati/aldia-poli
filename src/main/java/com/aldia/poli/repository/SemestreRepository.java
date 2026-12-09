package com.aldia.poli.repository;
import com.aldia.poli.model.Semestre;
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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Semestre s where s.id = :id and s.estudiante.correo = :correo")
    Optional<Semestre> bloquearPropio(Long id, String correo);
}
