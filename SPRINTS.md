# Sprints de AlDía Poli

Los sprints simulan incrementos Scrum sobre la versión base de AlDía Poli. Los sprints 1 a 4 quedaron integrados en `main` mediante el PR #1. El Sprint 5 se desarrolla en `entrega/sprint-5-frontend`.

| Sprint | Objetivo | Historias | Incremento |
| --- | --- | --- | --- |
| 1 | Registrar estudiantes y limitar el acceso a sus datos | HU-01, HU-02 | Apellido y política de contraseña en el registro, correo único normalizado, BCrypt y consultas por propietario. |
| 2 | Completar la gestión académica | HU-04 a HU-07 | Validación de periodos, fechas y códigos. Edición de materias y actividades, límite del 100%, eliminación con confirmación y cierre de semestre. |
| 3 | Mostrar el rendimiento y proyectar metas | HU-08 a HU-11 | Registro y edición de notas con Observer, acumulado parcial y definitiva, proyección de metas y promedio ponderado por créditos. |
| 4 | Consultar avisos e historial | HU-12, HU-13 | Recordatorios de uno y dos días calendario, control de duplicados, estados de lectura y vencimiento, e historial de semestres finalizados en modo de consulta. |
| 5 | Agilizar la navegación y la consulta académica | Interfaz y accesibilidad | Panel con accesos directos, menú adaptable, filtros de materias y avisos, y pantallas de acceso renovadas. |

**Pendiente.** HU-03 requiere un canal de entrega verificado para enviar el token de recuperación. La versión base no incluye ese servicio.

## Revisión

- Las siete pruebas unitarias cubren los cálculos de materia, las metas y el promedio ponderado, incluidos los casos sin datos, con nota cero y con porcentajes decimales.
- La revisión integrada con PostgreSQL 17 recorrió el registro, el inicio y cierre de sesión, el aislamiento entre dos cuentas, la edición de una actividad calificada, la deduplicación de recordatorios y la consulta del historial.

## Demostración

1. Registra un estudiante y crea un semestre en curso con fechas que incluyan las entregas.
2. Crea dos materias de créditos distintos. Configura en una dos actividades de 50% cada una. Califica solo una y consulta el acumulado, el promedio actual y la nota necesaria para llegar a 3,00.
3. Califica la segunda actividad para ver la definitiva. Abre el detalle del semestre para consultar su promedio ponderado y las materias que faltan por calificar.
4. Finaliza el semestre y ábrelo desde **Historial**. Las materias y sus notas siguen disponibles para consulta.

## Retrospectiva simulada

Completar primero la jerarquía de semestres, materias y actividades permitió probar los cálculos contra los mismos datos que usa el historial. En un siguiente sprint, el alta del canal de recuperación debe quedar resuelta antes de dar por cerrada HU-03.


## Sprint 5 · Interfaz y navegación

Como estudiante, quiero encontrar mis materias, entregas y avisos desde el panel para consultar mis pendientes en pocos pasos.

- El menú identifica la sección actual y puede usarse con teclado, incluso en pantallas pequeñas.
- Desde el panel se puede abrir una materia o saltar a una actividad pendiente concreta. Las actividades con nota y las de semestres finalizados quedan fuera de próximas entregas.
- La búsqueda de materias admite nombres, códigos y periodos. Los filtros sirven para consultar estados de materias, semestres, actividades y notificaciones.
- Las notas, el avance de evaluación y los estados se señalan con texto, iconos o barras con etiqueta.

La revisión del Sprint 5 incluyó el recorrido en Chromium con PostgreSQL 17, la navegación con teclado y seis pantallas a 320 px. Las siete pruebas de cálculo también pasaron.

El diseño toma el verde y el amarillo del [sitio oficial del Poli](https://www.politecnicojic.edu.co/) como referencia. La imagen del campus es ilustrativa. Los estilos, las fuentes y los iconos se sirven desde la aplicación.
