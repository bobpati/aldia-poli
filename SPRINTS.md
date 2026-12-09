# Sprints de AlDía Poli

Los cuatro sprints simulan incrementos Scrum sobre la versión base del proyecto. La rama `entrega/sprints` conserva un commit por incremento.

| Sprint | Objetivo | Historias | Incremento |
| --- | --- | --- | --- |
| 1 | Registrar estudiantes y limitar el acceso a sus datos | HU-01, HU-02 | Apellido y política de contraseña en el registro, correo único normalizado, BCrypt y consultas por propietario. |
| 2 | Completar la gestión académica | HU-04 a HU-07 | Validación de periodos, fechas y códigos. Edición de materias y actividades, límite del 100%, eliminación con confirmación y cierre de semestre. |
| 3 | Mostrar el rendimiento y proyectar metas | HU-08 a HU-11 | Registro y edición de notas con Observer, acumulado parcial y definitiva, proyección de metas y promedio ponderado por créditos. |
| 4 | Consultar avisos e historial | HU-12, HU-13 | Recordatorios de uno y dos días calendario, control de duplicados, estados de lectura y vencimiento, e historial de semestres finalizados en modo de consulta. |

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
