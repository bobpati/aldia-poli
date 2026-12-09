package com.aldia.poli.service;

import com.aldia.poli.model.Materia;
import com.aldia.poli.model.Parcial;
import com.aldia.poli.model.Semestre;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.aldia.poli.service.CalculoService.EstadoMeta.*;
import static org.junit.jupiter.api.Assertions.*;

class CalculoServiceTest {
    private final CalculoService service = new CalculoService();

    @Test
    void calculaAcumuladoYPromedioSobreLoEvaluado() {
        Materia materia = new Materia();
        agregarActividad(materia, 30, 4.0);
        agregarActividad(materia, 20, 3.5);
        agregarActividad(materia, 25, null);
        var resumen = service.resumirMateria(materia);
        assertDecimal("1.90", resumen.acumulado());
        assertDecimal("3.80", resumen.promedioActual());
        assertDecimal("75", resumen.configurado());
        assertDecimal("50", resumen.evaluado());
        assertDecimal("50", resumen.pendiente());
        assertDecimal("25", resumen.disponible());
        assertFalse(resumen.definitiva());
    }

    @Test
    void diferenciaUnaNotaCeroDeLaAusenciaDeNotas() {
        Materia materia = new Materia();
        agregarActividad(materia, 100, null);
        var resumen = service.resumirMateria(materia);
        assertNull(resumen.promedioActual());
        assertFalse(resumen.enRiesgo());
        materia.getActividades().getFirst().registrarCalificacion(0, "");
        resumen = service.resumirMateria(materia);
        assertDecimal("0", resumen.promedioActual());
        assertTrue(resumen.enRiesgo());
        assertTrue(resumen.definitiva());
    }

    @Test
    void reconoceUnaEstructuraDecimalCompleta() {
        Materia materia = new Materia();
        agregarActividad(materia, 33.33, 3.0);
        agregarActividad(materia, 33.33, 3.0);
        agregarActividad(materia, 33.34, 3.0);
        var resumen = service.resumirMateria(materia);
        assertTrue(resumen.definitiva());
        assertFalse(resumen.enRiesgo());
        assertDecimal("3", resumen.acumulado());
    }

    @Test
    void proyectaMetasIncluyendoPorcentajeSinConfigurar() {
        Materia materia = new Materia();
        agregarActividad(materia, 50, 3.8);
        var resumen = service.resumirMateria(materia);
        var proyeccion = service.proyectarMeta(resumen, new BigDecimal("3.0"));
        assertEquals(POSIBLE, proyeccion.estado());
        assertDecimal("2.20", proyeccion.notaNecesaria());
        assertEquals(ASEGURADA, service.proyectarMeta(resumen, new BigDecimal("1.90")).estado());
        assertEquals(POSIBLE, service.proyectarMeta(resumen, new BigDecimal("4.40")).estado());
        assertEquals(IMPOSIBLE, service.proyectarMeta(resumen, new BigDecimal("4.400001")).estado());
        assertThrows(IllegalArgumentException.class, () -> service.proyectarMeta(resumen, new BigDecimal("5.1")));
    }

    @Test
    void comparaLaMetaDirectamenteCuandoTodaLaMateriaEstaEvaluada() {
        Materia materia = new Materia();
        agregarActividad(materia, 100, 3.0);
        var resumen = service.resumirMateria(materia);
        assertEquals(ALCANZADA, service.proyectarMeta(resumen, new BigDecimal("3.0")).estado());
        assertEquals(NO_ALCANZADA, service.proyectarMeta(resumen, new BigDecimal("3.1")).estado());
    }

    @Test
    void ponderaPorCreditosYExcluyeLasMateriasSinCalificacion() {
        Semestre semestre = new Semestre();
        Materia primera = agregarMateria(semestre, 3);
        Materia segunda = agregarMateria(semestre, 2);
        agregarActividad(primera, 100, 4.0);
        agregarActividad(segunda, 100, 3.0);
        assertTrue(service.resumirSemestre(semestre).definitivo());
        Materia pendiente = agregarMateria(semestre, 8);
        var resumen = service.resumirSemestre(semestre);
        assertDecimal("3.60", resumen.promedio());
        assertEquals(5, resumen.creditosEvaluados());
        assertFalse(resumen.definitivo());
        assertNull(resumen.materias().getLast().nota());

        agregarActividad(pendiente, 40, 5.0);
        resumen = service.resumirSemestre(semestre);
        assertEquals(13, resumen.creditosEvaluados());
        assertEquals(58.0 / 13, resumen.promedio().doubleValue(), 0.0000001);
        assertFalse(resumen.definitivo());
    }

    @Test
    void noInventaUnPromedioSemestralSinNotas() {
        Semestre semestre = new Semestre();
        agregarMateria(semestre, 3);
        assertNull(service.resumirSemestre(semestre).promedio());
    }

    private static Materia agregarMateria(Semestre semestre, int creditos) {
        Materia materia = new Materia();
        materia.setCreditos(creditos);
        semestre.agregarMateria(materia);
        return materia;
    }

    private static void agregarActividad(Materia materia, double porcentaje, Double nota) {
        Parcial actividad = new Parcial();
        actividad.setNombre("Evaluación");
        actividad.setPorcentaje(porcentaje);
        materia.agregarActividad(actividad);
        if (nota != null) {
            actividad.registrarCalificacion(nota, "");
        }
    }

    private static void assertDecimal(String esperado, BigDecimal resultado) {
        assertEquals(0, new BigDecimal(esperado).compareTo(resultado));
    }
}
