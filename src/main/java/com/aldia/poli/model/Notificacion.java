package com.aldia.poli.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificacion", uniqueConstraints =
    @UniqueConstraint(name = "uk_recordatorio_actividad_ventana", columnNames = {"actividad_id", "dias_recordatorio"}))
public class Notificacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 800) private String mensaje;
    @Column(name = "fecha_envio", nullable = false) private LocalDateTime fechaEnvio = LocalDateTime.now();
    @Column(nullable = false) private boolean leida = false;
    @Column(name = "dias_recordatorio") private Integer diasRecordatorio;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "persona_id", nullable = false)
    private Persona persona;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actividad_id")
    private ActividadEvaluativa actividad;

    public Long getId() { return id; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    public LocalDateTime getFechaEnvio() { return fechaEnvio; }
    public void setFechaEnvio(LocalDateTime fechaEnvio) { this.fechaEnvio = fechaEnvio; }
    public boolean isLeida() { return leida; }
    public void setLeida(boolean leida) { this.leida = leida; }
    public Persona getPersona() { return persona; }
    public void setPersona(Persona persona) { this.persona = persona; }
    public ActividadEvaluativa getActividad() { return actividad; }
    public void setActividad(ActividadEvaluativa actividad) { this.actividad = actividad; }
    public void setDiasRecordatorio(Integer diasRecordatorio) { this.diasRecordatorio = diasRecordatorio; }

    public Estado estado(LocalDate hoy) {
        if (leida) {
            return Estado.LEIDA;
        }
        boolean recordatorio = diasRecordatorio != null || mensaje.startsWith("Recordatorio: ");
        if (recordatorio && actividad != null && actividad.getFechaEntrega().isBefore(hoy)) {
            return Estado.VENCIDA;
        }
        return Estado.PENDIENTE;
    }

    public enum Estado { PENDIENTE, LEIDA, VENCIDA }
}
