package com.aldia.poli.repository;
import com.aldia.poli.model.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    Optional<Notificacion> findByIdAndPersonaCorreo(Long id, String correo);
    List<Notificacion> findTop30ByPersonaCorreoOrderByFechaEnvioDesc(String correo);
    long countByPersonaCorreoAndLeidaFalse(String correo);
    @Query("""
        select (count(n) > 0) from Notificacion n where n.actividad.id = :actividadId
            and (n.diasRecordatorio = :dias or (n.diasRecordatorio is null and n.mensaje like :mensajeAnterior))
        """)
    boolean existeRecordatorio(Long actividadId, int dias, String mensajeAnterior);

    @Modifying(flushAutomatically = true)
    @Query("""
        delete from Notificacion n where n.actividad.id = :actividadId
            and (n.diasRecordatorio is not null or n.mensaje like 'Recordatorio: %')
        """)
    void eliminarRecordatorios(Long actividadId);
}
