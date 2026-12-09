package com.aldia.poli.repository;
import com.aldia.poli.model.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    Optional<Notificacion> findByIdAndPersonaCorreo(Long id, String correo);
    List<Notificacion> findTop30ByPersonaCorreoOrderByFechaEnvioDesc(String correo);
    long countByPersonaCorreoAndLeidaFalse(String correo);
    boolean existsByPersonaCorreoAndActividadIdAndMensajeContaining(String correo, Long actividadId, String texto);
}
