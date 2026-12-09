package com.aldia.poli.service;

import com.aldia.poli.model.EstadoSemestre;
import com.aldia.poli.repository.ActividadRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class RecordatorioScheduler {
    private final ActividadRepository actividadRepository;
    private final NotificacionService notificacionService;

    public RecordatorioScheduler(ActividadRepository actividadRepository, NotificacionService notificacionService) {
        this.actividadRepository = actividadRepository;
        this.notificacionService = notificacionService;
    }

    @Scheduled(cron = "${app.recordatorios.cron:0 0 * * * *}")
    public void generarRecordatorios() {
        LocalDate hoy = LocalDate.now();
        for (int dias : new int[]{1, 2}) {
            LocalDate fecha = hoy.plusDays(dias);
            actividadRepository.buscarPendientesParaRecordatorio(fecha, EstadoSemestre.FINALIZADO)
                .forEach(id -> notificacionService.generarRecordatorio(id, fecha, dias));
        }
    }
}
