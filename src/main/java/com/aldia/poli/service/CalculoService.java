package com.aldia.poli.service;

import com.aldia.poli.model.ActividadEvaluativa;
import com.aldia.poli.model.Materia;
import com.aldia.poli.model.Semestre;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;

@Service
public class CalculoService {
    public static final BigDecimal NOTA_APROBACION = new BigDecimal("3.0");
    private static final BigDecimal NOTA_MAXIMA = new BigDecimal("5.0");
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    public ResumenMateria resumirMateria(Materia materia) {
        BigDecimal acumulado = BigDecimal.ZERO;
        BigDecimal configurado = BigDecimal.ZERO;
        BigDecimal evaluado = BigDecimal.ZERO;
        for (ActividadEvaluativa actividad : materia.getActividades()) {
            BigDecimal porcentaje = BigDecimal.valueOf(actividad.getPorcentaje());
            configurado = configurado.add(porcentaje);
            if (actividad.getCalificacion() != null) {
                BigDecimal nota = BigDecimal.valueOf(actividad.getCalificacion().getValor());
                acumulado = acumulado.add(nota.multiply(porcentaje).movePointLeft(2));
                evaluado = evaluado.add(porcentaje);
            }
        }
        return new ResumenMateria(acumulado, configurado, evaluado);
    }

    public ProyeccionMeta proyectarMeta(ResumenMateria resumen, BigDecimal meta) {
        if (meta.signum() < 0 || meta.compareTo(NOTA_MAXIMA) > 0) {
            throw new IllegalArgumentException("La meta debe estar entre 0 y 5.");
        }
        BigDecimal diferencia = meta.subtract(resumen.acumulado());
        BigDecimal porEvaluar = resumen.pendiente().movePointLeft(2);
        if (porEvaluar.signum() == 0) {
            if (!resumen.definitiva()) {
                return new ProyeccionMeta(EstadoMeta.ESTRUCTURA_INVALIDA, null);
            }
            EstadoMeta estado = diferencia.signum() <= 0 ? EstadoMeta.ALCANZADA : EstadoMeta.NO_ALCANZADA;
            return new ProyeccionMeta(estado, null);
        }
        if (diferencia.signum() <= 0) {
            return new ProyeccionMeta(EstadoMeta.ASEGURADA, BigDecimal.ZERO);
        }
        EstadoMeta estado = diferencia.compareTo(NOTA_MAXIMA.multiply(porEvaluar)) > 0
            ? EstadoMeta.IMPOSIBLE : EstadoMeta.POSIBLE;
        return new ProyeccionMeta(estado, diferencia.divide(porEvaluar, MathContext.DECIMAL128));
    }

    public ResumenSemestre resumirSemestre(Semestre semestre) {
        List<NotaMateria> notas = new ArrayList<>();
        BigDecimal sumaPonderada = BigDecimal.ZERO;
        long creditosEvaluados = 0;
        for (Materia materia : semestre.getMaterias()) {
            ResumenMateria resumen = resumirMateria(materia);
            BigDecimal nota = resumen.definitiva() ? resumen.acumulado() : resumen.promedioActual();
            notas.add(new NotaMateria(materia, nota, resumen.definitiva()));
            if (nota != null) {
                sumaPonderada = sumaPonderada.add(nota.multiply(BigDecimal.valueOf(materia.getCreditos())));
                creditosEvaluados += materia.getCreditos();
            }
        }
        BigDecimal promedio = creditosEvaluados == 0 ? null
            : sumaPonderada.divide(BigDecimal.valueOf(creditosEvaluados), MathContext.DECIMAL128);
        boolean definitivo = promedio != null && notas.stream().allMatch(NotaMateria::definitiva);
        return new ResumenSemestre(List.copyOf(notas), promedio, creditosEvaluados, definitivo);
    }

    public record ResumenMateria(BigDecimal acumulado, BigDecimal configurado, BigDecimal evaluado) {
        public BigDecimal disponible() { return CIEN.subtract(configurado).max(BigDecimal.ZERO); }
        public BigDecimal pendiente() { return CIEN.subtract(evaluado).max(BigDecimal.ZERO); }
        public boolean definitiva() { return configurado.compareTo(CIEN) == 0 && evaluado.compareTo(CIEN) == 0; }

        public BigDecimal promedioActual() {
            return evaluado.signum() == 0 ? null : acumulado.divide(evaluado.movePointLeft(2), MathContext.DECIMAL128);
        }

        public boolean enRiesgo() {
            return evaluado.signum() > 0 && acumulado.compareTo(NOTA_APROBACION.multiply(evaluado.movePointLeft(2))) < 0;
        }
    }

    public enum EstadoMeta { ASEGURADA, POSIBLE, IMPOSIBLE, ALCANZADA, NO_ALCANZADA, ESTRUCTURA_INVALIDA }

    public record ProyeccionMeta(EstadoMeta estado, BigDecimal notaNecesaria) {}

    public record NotaMateria(Materia materia, BigDecimal nota, boolean definitiva) {}

    public record ResumenSemestre(List<NotaMateria> materias, BigDecimal promedio, long creditosEvaluados,
                                  boolean definitivo) {}
}
