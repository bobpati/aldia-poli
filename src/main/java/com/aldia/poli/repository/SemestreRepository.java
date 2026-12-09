package com.aldia.poli.repository;
import com.aldia.poli.model.Semestre;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface SemestreRepository extends JpaRepository<Semestre, Long> {
    List<Semestre> findByEstudianteCorreoOrderByFechaInicioDesc(String correo);
    Optional<Semestre> findByIdAndEstudianteCorreo(Long id, String correo);
}
