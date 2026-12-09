# **AlDía Poli**

## **¿Qué es AlDía Poli?**
**AlDía Poli** es un sistema diseñado para que los estudiantes gestionen y consulten su información académica (materias, actividades evaluativas, notas, promedios, semestres y notificaciones) de una forma más eficiente y en un solo lugar.

---

## **Problema identificado**
Los estudiantes necesitan consultar constantemente su rendimiento académico y calcular cuánto deben obtener en las actividades restantes para alcanzar una nota determinada. Si este proceso se realiza manualmente, pueden presentarse errores en los cálculos, pérdida de información y falta de seguimiento oportuno. Además, como estudiantes hemos identificado que de forma digital no existe un sitio centralizado para realizar todas estas operaciones. Así es como nace **AlDía Poli**.

---

## **Visión funcional del proyecto**
El proyecto busca convertirse en una plataforma académica que centralice la información del estudiante y automatice:

* **Registro y consulta** de materias.
* **Registro de actividades** y porcentajes.
* **Cálculo automático** de notas parciales y definitivas.
* **Proyección** de notas necesarias.
* **Seguimiento** del promedio semestral.
* **Notificaciones** sobre actividades, entregas o cambios en las calificaciones.
* **Consulta histórica** por semestre.

---

## **Propuesta del proyecto**
Desarrollar una aplicación web denominada **AlDía Poli**, orientada a estudiantes del Politécnico, que permita administrar su información académica de forma sencilla, segura y centralizada.

La plataforma debe permitir que cada estudiante registre sus materias y actividades evaluativas, ingrese sus calificaciones y consulte automáticamente su desempeño. El sistema calculará el promedio de cada materia, el promedio general del semestre y las notas requeridas en las actividades pendientes.

Además, se propone implementar un sistema de notificaciones que informe sobre fechas de entrega, actividades próximas, cambios en las notas y situaciones académicas relevantes.

---

## **Módulos principales**

### 1. Autenticación
* Registro de usuarios.
* Inicio y cierre de sesión.
* Validación de datos.
* Recuperación y cambio de contraseña.

### 2. Gestión académica
* Creación y consulta de semestres.
* Registro, edición y eliminación de materias.
* Asociación de actividades evaluativas a cada materia.

### 3. Gestión de notas
* Registro y modificación de calificaciones.
* Configuración de porcentajes.
* Cálculo de notas parciales y definitivas.
* Proyección de notas restantes.

### 4. Promedios
* Promedio por materia.
* Promedio semestral.
* Consulta del rendimiento histórico.

### 5. Notificaciones
* Recordatorios de actividades.
* Alertas sobre fechas de entrega.
* Avisos relacionados con cambios en las calificaciones.

---

## **Objetivos del proyecto**

### Objetivo general
Desarrollar una aplicación web que permita a los estudiantes del Politécnico gestionar, consultar y analizar su información académica, automatizando el cálculo de notas y promedios, y proporcionando notificaciones oportunas sobre sus actividades y compromisos académicos.

### Objetivos específicos
1. **Autenticación y Seguridad:** Diseñar un módulo de autenticación que permita registrar usuarios y proteger el acceso a la información académica.
2. **Estructura Académica:** Permitir el registro, edición, consulta y eliminación de semestres y materias.
3. **Gestión de Evaluaciones:** Implementar la gestión de actividades evaluativas asociadas a cada materia, incluyendo tipo, porcentaje, fecha y calificación.
4. **Cálculo Automático:** Automatizar el cálculo de notas parciales, notas definitivas y promedios por materia.
5. **Promedio Semestral:** Calcular el promedio general de cada semestre a partir de las materias registradas y sus respectivos créditos.
6. **Proyección de Notas:** Proporcionar una herramienta que permita determinar las calificaciones necesarias en las actividades pendientes para alcanzar una nota objetivo.
7. **Sistema de Alertas:** Implementar un sistema de notificaciones para recordar fechas de entrega y comunicar cambios importantes en el rendimiento académico.
8. **Histórico Académico:** Permitir la consulta histórica del desempeño académico organizado por semestres.
9. **Arquitectura:** Aplicar una arquitectura MVC que facilite la separación entre la interfaz, la lógica de negocio y la gestión de datos.
10. **Patrones de Diseño:** Utilizar el patrón Observer para actualizar automáticamente los promedios y notificaciones cuando se modifique una calificación.
11. **Validación:** Validar la información ingresada para evitar porcentajes inválidos, notas fuera del rango permitido y datos incompletos.
12. **Diseño Responsivo:** Diseñar una interfaz clara y adaptable que permita consultar la información académica desde computadores y dispositivos móviles.

## **Stack de Tecnologías**
- Java 21
- Spring Boot 3.4.5
- Thymeleaf
- Spring Data JPA 
- PostgreSQL 17
- Bootstrap 5
- Maven

## Arquitectura y patrón
- **MVC**: La arquitectura del proyecto se divide en:
  - controladores web 
  - Servicios/modelo de dominio  
  - vistas Thymeleaf.
- **Observer**: `ActividadEvaluativa` actúa como `ISubject`. Al registrar o modificar una calificación se notifica a `RendimientoObserver`, que recalcula el promedio actual y genera una notificación interna.

## **Funciones incluidas**
- Registro e inicio/cierre de sesión.
- CRUD básico de semestres y materias.
- Actividades tipo Parcial, Quiz y Taller.
- Porcentajes con validación de suma máxima del 100%.
- Registro/modificación de notas entre 0.0 y 5.0.
- Promedio actual y acumulado definitivo.
- Promedio ponderado por créditos disponible en servicio.
- Meta académica: nota necesaria en el porcentaje restante.
- Dashboard con materias en riesgo (< 3.0).
- Próximas actividades.
- Notificaciones internas por cambio de nota.
- Recordatorios automáticos internos a 24 y 48 horas.
- Diseño responsive con Bootstrap.
## **Pasos de Instalacion**
## 1. Crear la base de datos
En PostgreSQL 17:

```sql
CREATE DATABASE aldia_poli;
```

Las tablas se crean automáticamente con JPA (`ddl-auto=update`).

## 2. Variables de entorno
Valores por defecto locales:

```text
DB_URL=jdbc:postgresql://localhost:5432/aldia_poli
DB_USERNAME=postgres
DB_PASSWORD="Contraseña Personalizada"
PORT=8080
```

Se recomienda configurar `DB_PASSWORD` en el sistema y no subir credenciales reales a GitHub.


## 3.Clonar Repositorio

```bash
git clone https://github.com/bobpati/aldia-poli
```
## 4. Ejecutar
Con Java 21 y Maven instalados:

```bash
mvn clean compile
mvn spring-boot:run
```

Abrir `http://localhost:8080` o el puerto definido.





Build command:
```bash
mvn clean package -DskipTests
```

Start command:
```bash
java -jar target/aldia-poli-0.0.1-SNAPSHOT.jar
```

## Estructura principal
```text
src/main/java/com/aldia/poli/
├── config/
├── controller/
├── dto/
├── model/
├── observer/
├── repository/
└── service/
```

## Validaciones académicas
- Nota: 0.0 a 5.0.
- Créditos: mayores que 0.
- Cada actividad: porcentaje > 0 y <= 100.
- Suma de porcentajes por materia: no puede superar 100%.
- La fecha final de un semestre no puede ser anterior a la inicial.

---
# Documentación del Proyecto: AlDía Poli

## Requisitos Funcionales

* **Registro de Usuario:** El sistema permitirá crear cuentas con correo institucional y contraseña.
* **Gestión de Materias:** El usuario podrá crear, editar y eliminar materias del semestre.
* **Configuración de Créditos:** Permitir asignar el número de créditos a cada materia para calcular el promedio ponderado total.
* **Ingreso de Cortes/Porcentajes:** Definir la estructura de evaluación (Ej: Corte 1: 30%, Corte 2: 30%, Corte 3: 40%).
* **Carga de Notas:** El usuario podrá registrar las calificaciones obtenidas en cada actividad evaluativa.
* **Cálculo Automático de Promedio:** La app debe mostrar el promedio actual de la materia en tiempo real tras cada nota ingresada.
* **Cálculo de Nota Necesaria:** Función para calcular cuánto puntaje mínimo se requiere en el examen final para aprobar (según la nota meta).
* **Calendario Académico:** Visualización tipo agenda con todas las fechas de exámenes y entregas.
* **Alertas de Proximidad:** Notificaciones automáticas 24 y 48 horas antes de una evaluación.
* **Visualización de Horario:** Mostrar las horas y salones de clase de forma organizada por días.
* **Dashboard de Estado:** Pantalla principal con un resumen de materias "en riesgo" (promedio bajo 3.0).
* **Exportación de Datos:** Generar un reporte en PDF del estado académico actual.
* **Soporte de Calificación Numérica.**
* **Adjuntar Archivos:** Poder subir fotos de los programas de curso o rúbricas a cada materia.
* **Sincronización en la Nube:** Guardar los datos para acceder desde diferentes dispositivos.
* **Historial Académico:** Registro de promedios de semestres anteriores.
* **Buscador de Materias:** Filtrar actividades o notas por nombre de asignatura.
* **Configuración de Notificaciones:** Personalizar sonidos y horarios de silencio para las alertas.

---

## Requisitos No Funcionales

* **Usabilidad:** La interfaz debe ser intuitiva, permitiendo registrar una nota en menos de 3 clics.
* **Disponibilidad:** La aplicación debe estar operativa el 99% del tiempo, especialmente en épocas de finales.
* **Seguridad:** Los datos de las notas y el perfil del estudiante deben estar cifrados y protegidos.
* **Portabilidad:** La aplicación debe funcionar correctamente tanto en sistemas Android como iOS (o navegadores web modernos).

---

## Diseño y Recursos



* **Diagrama BD:** 
![alt text](image.png)

---

## Actores del Sistema

### Actor principal
* **Estudiante:** Registra su información académica, consulta notas, calcula promedios y administra sus actividades.

### Actores secundarios
* **Sistema de notificaciones:** Genera y envía recordatorios.
* **Administrador del sistema:** Actor opcional para una versión futura, encargado de administrar usuarios o configuraciones generales.

---

## Historias de Usuario

### Épica 1: Autenticación y cuenta
> **Descripción de la Épica:** Esta épica agrupa todas las funcionalidades orientadas a la gestión de identidad, control de acceso y seguridad de los estudiantes en la plataforma. Su propósito es garantizar la privacidad de la información académica mediante mecanismos robustos de registro, autenticación basada en credenciales y recuperación de acceso, asegurando que cada usuario interactúe únicamente con sus propios datos.

#### HU-01: Registrar usuario
**Como** estudiante,  
**quiero** crear una cuenta en la plataforma,  
**porque** necesito acceder de forma segura a mi información académica.

**Criterios de aceptación:**
* **Entradas y Validación:** El sistema debe solicitar nombre, apellido, correo institucional o personal y contraseña. El correo debe cumplir con un formato válido estándar. La contraseña debe exigir mínimo 8 caracteres, al menos una mayúscula, una minúscula y un número.
* **Consulta previa:** Al enviar el formulario, el sistema consulta la base de datos para verificar que el correo no exista previamente. Si existe, muestra un error de correo duplicado.
* **Persistencia en BDD:** Al validar los datos, el sistema encripta la contraseña y guarda el nuevo usuario en la tabla de usuarios con estado `ACTIVO`.
* **Notificación y Confirmación:** Tras guardar en la base de datos, el sistema dispara un correo electrónico de bienvenida al usuario confirmando la creación exitosa de la cuenta.
* **Flujo final:** El usuario es redirigido automáticamente a la pantalla de inicio de sesión.

#### HU-02: Iniciar sesión
**Como** estudiante,  
**quiero** iniciar sesión con mi correo y contraseña,  
**porque** necesito consultar y administrar mis datos académicos.

**Criterios de aceptación:**
* **Entradas:** El sistema solicita correo y contraseña.
* **Verificación en BDD:** El sistema busca el usuario por correo en la base de datos y valida la coincidencia de la contraseña encriptada.
* **Generación de Sesión:** Si la autenticación es exitosa, se genera un token de sesión que vincula las peticiones subsecuentes al ID del usuario autenticado.
* **Pista de Auditoría:** Se registra en la base de datos la fecha y hora del último acceso.
* **Manejo de Errores:** Si los datos son incorrectos, muestra el mensaje *"Correo o contraseña incorrectos"* sin detallar qué campo falló.
* **Aislamiento de datos:** Toda la información consultada posteriormente en la plataforma se filtra únicamente por el usuario autenticado.

#### HU-03: Recuperar contraseña
**Como** estudiante,  
**quiero** recuperar mi contraseña,  
**porque** necesito volver a acceder a mi cuenta si la olvido.

**Criterios de aceptación:**
* **Solicitud y Validación:** El usuario ingresa su correo registrado. El sistema valida la existencia del correo en la base de datos.
* **Notificación:** Si el correo existe en la base de datos, el sistema genera un token temporal de restablecimiento (con validez de 15 a 30 minutos) y envía un correo electrónico al estudiante con un enlace seguro.
* **Actualización en BDD:** Al ingresar al enlace y enviar la nueva clave, el sistema valida requisitos de seguridad, la encripta, invalida el token temporal y actualiza el campo en la base de datos.
* **Confirmación:** La contraseña anterior deja de ser válida de inmediato y se notifica la confirmación del cambio por correo electrónico.

---

### Épica 2: Gestión académica
> **Descripción de la Épica:** Comprende la estructuración del mapa académico del estudiante a lo largo de su carrera. Permite organizar jerárquicamente la información en semestres, materias y sus correspondientes esquemas de evaluación (tipos de actividades evaluativas, ponderaciones y fechas). Define el marco sobre el cual se ejecutarán los cálculos de calificaciones y el seguimiento del calendario.

#### HU-04: Registrar semestre
**Como** estudiante,  
**quiero** registrar un semestre académico,  
**porque** necesito organizar mis materias y resultados por periodo.

**Criterios de aceptación:**
* **Entradas y Validación:** Requiere año (ejemplo: 2026), periodo (ejemplo: 1 o 2), fecha de inicio y fecha de finalización. La fecha de finalización debe ser posterior a la fecha de inicio.
* **Unicidad:** El sistema valida en la base de datos que no exista un semestre previo registrado para el mismo periodo y usuario.
* **Asignación de Estado:** Evalúa la fecha actual respecto al rango ingresado y asigna el estado `EN CURSO` o `FINALIZADO`.
* **Persistencia en BDD:** Crea y guarda el registro en la tabla de semestres asociado al usuario.
* **Confirmación:** Muestra un mensaje en pantalla confirmando *"Semestre creado exitosamente"*.

#### HU-05: Registrar materia
**Como** estudiante,  
**quiero** agregar una materia a un semestre,  
**porque** necesito llevar el control de sus actividades y calificaciones.

**Criterios de aceptación:**
* **Entradas y Validación:** Solicita nombre de la materia, código o identificador (opcional) y número de créditos. El sistema bloquea o impide guardar si los créditos son menores o iguales a cero.
* **Asociación y BDD:** La materia queda obligatoriamente vinculada a un semestre existente y se almacena en la tabla de materias.
* **Edición y Eliminación:** Permite editar los datos de la materia o eliminarla. Si se elimina, se aplica borrado en la base de datos en cascada para todas sus actividades y calificaciones previa confirmación del usuario.

#### HU-06: Registrar actividad evaluativa
**Como** estudiante,  
**quiero** registrar las actividades evaluativas de una materia,  
**porque** necesito organizar los porcentajes y calificaciones del curso.

**Criterios de aceptación:**
* **Catálogo de Tipos de Actividades:** Permite seleccionar el tipo entre: Examen / Parcial, Taller / Trabajo, Quiz / Control de lectura, Proyecto / Entrega final, Exposición, Laboratorio / Práctica u Otro.
* **Lógica de Porcentajes:** El porcentaje debe ser mayor a 0%. El sistema suma en la base de datos los porcentajes existentes. Si la suma existente más el nuevo porcentaje supera el 100%, detiene el guardado e informa el porcentaje máximo disponible.
* **Flujo Registro -> Notificación -> BDD:**
  1. **Registro:** El usuario ingresa tipo, nombre, porcentaje y fecha de entrega.
  2. **Persistencia en BDD:** El sistema almacena la actividad en la tabla de actividades vinculada a la materia, marcándola como `PENDIENTE`.
  3. **Notificación:** Al guardarse en la base de datos con fecha futura, el sistema programa automáticamente un evento o recordatorio en la cola de notificaciones.
  4. **Confirmación:** La interfaz confirma el registro y la programación del aviso.

#### HU-07: Modificar o eliminar una actividad
**Como** estudiante,  
**quiero** modificar o eliminar una actividad evaluativa,  
**porque** necesito mantener actualizada la información de la materia.

**Criterios de aceptación:**
* **Edición:** Al cambiar tipo, fecha o porcentaje, recalcula el porcentaje acumulado para no exceder el 100%. Si cambia la fecha de entrega, actualiza automáticamente la notificación programada en la base de datos.
* **Confirmación de Eliminación:** Despliega un mensaje de confirmación antes de borrar (*"¿Está seguro de eliminar esta actividad? Se actualizará el cálculo de la nota de la materia"*).
* **Recálculo de Notas:** Al editar o eliminar una actividad con calificación previa, el sistema ejecuta un recálculo automático en la base de datos de la nota acumulada de la materia y actualiza el promedio.

---

### Épica 3: Gestión y cálculo de notas
> **Descripción de la Épica:** Agrupa las reglas de negocio matemático y algorítmico de la plataforma. Permite la captura de calificaciones individuales, el cálculo automático de promedios acumulados y definitivos ponderados por porcentaje y por créditos, así como la simulación proactiva ("nota necesaria") para proyectar el rendimiento requerido en actividades pendientes.

#### HU-08: Registrar calificación
**Como** estudiante,  
**quiero** ingresar la calificación obtenida en una actividad,  
**porque** necesito conocer mi rendimiento en la materia.

**Criterios de aceptación:**
* **Entradas y Rango:** La nota debe estar dentro del rango permitido (ejemplo: 0.0 a 5.0).
* **Flujo e Interacción en BDD:**
  1. **Captura:** El usuario ingresa la nota obtenida.
  2. **Persistencia en BDD:** La nota se actualiza en la tabla de actividades y el estado pasa de `PENDIENTE` a `CALIFICADA`.
  3. **Recálculo Automático:** Se dispara la lógica de cálculo que toma las notas registradas, actualiza la nota acumulada ponderada según el porcentaje de cada actividad y guarda la actualización de la materia en la base de datos.
  4. **Pantalla:** Refleja automáticamente el promedio actualizado de la materia.

#### HU-09: Consultar nota definitiva de una materia
**Como** estudiante,  
**quiero** consultar la nota acumulada o definitiva de una materia,  
**porque** necesito conocer mi resultado académico.

**Criterios de aceptación:**
* **Cálculo y Diferenciación:**
  * **Nota Acumulada:** Se calcula como la suma de cada `(Nota x Porcentaje)` dividida entre la suma del `Porcentaje Evaluado` hasta el momento.
  * **Nota Definitiva:** Se calcula como la suma de cada `(Nota x Porcentaje)` sobre el 100% de la materia. Si existen notas pendientes, refleja la contribución acumulada actual.
* **Interacción:** El sistema consulta las actividades clasificándolas según su tipo (Parciales, Talleres, Quices, etc.) mostrando cuáles están calificadas y cuáles están pendientes.

#### HU-10: Calcular nota necesaria
**Como** estudiante,  
**quiero** saber qué nota necesito en las actividades pendientes,  
**porque** necesito alcanzar una nota objetivo.

**Criterios de aceptación:**
* **Entrada:** Solicita la nota objetivo esperada (ejemplo: 3.0 o 4.0).
* **Algoritmo de Cálculo:** Resta de la nota objetivo los puntos acumulados actuales, y divide esa diferencia entre el porcentaje pendiente de evaluación.
* **Respuestas e Informes:**
  * Si la nota requerida está entre `0.0` y `5.0`: Muestra *"Necesitas un promedio de X.X en el Y% pendiente"*.
  * Si la nota requerida es mayor a `5.0`: Muestra la alerta *"Nota objetivo imposible de alcanzar (requerirías X.X)"*.
  * Si la nota requerida es menor a `0.0`: Muestra *"¡Ya alcanzaste tu nota objetivo!"*.

#### HU-11: Consultar promedio semestral
**Como** estudiante,  
**quiero** consultar mi promedio general del semestre,  
**porque** necesito evaluar mi desempeño académico global.

**Criterios de aceptación:**
* **Cálculo Ponderado por Créditos:** Se obtiene multiplicando la nota de cada materia por sus créditos, sumando todos los resultados y dividiendo esa suma entre la cantidad total de créditos del semestre.
* **Interacción y BDD:** Consulta todas las materias asociadas al semestre seleccionado. Si hay materias en curso sin totalizar, permite elegir si el promedio se calcula con la nota acumulada actual o únicamente con materias finalizadas.
* **Actualización:** Cualquier modificación de notas en la base de datos actualiza en tiempo real el promedio semestral mostrado.

---

### Épica 4: Notificaciones y seguimiento
> **Descripción de la Épica:** Abarca el sistema de alertas tempranas, recordatorios de entrega y la trazabilidad del historial académico del usuario a lo largo de los periodos lectivos. Su finalidad es evitar el vencimiento involuntario de entregas mediante avisos oportunos y ofrecer reportes analíticos de evolución académica entre semestres.

#### HU-12: Recibir recordatorios
**Como** estudiante,  
**quiero** recibir notificaciones sobre actividades próximas,  
**porque** necesito evitar olvidar fechas importantes.

**Criterios de aceptación:**
* **Programación y Frecuencia:** Genera alertas automáticas en la base de datos según las fechas de entrega: a 3 días, 24 horas y el mismo día del vencimiento.
* **Flujo de Notificación (Proceso automático -> Registro -> BDD):**
  1. **Escaneo:** Un proceso automático revisa en la base de datos las actividades pendientes con entregas próximas.
  2. **Creación:** Genera un registro en la tabla de notificaciones asignando estado `PENDIENTE`.
  3. **Aviso:** Muestra la alerta en la plataforma e indica materia, tipo de actividad, nombre y fecha límite.
* **Acción del Usuario:** Al hacer clic, el usuario puede marcarla como leída. El sistema actualiza su estado a `LEÍDA` en la base de datos y redirige al detalle de la actividad.

#### HU-13: Consultar historial académico
**Como** estudiante,  
**quiero** consultar mis semestres anteriores,  
**porque** necesito analizar la evolución de mi rendimiento académico.

**Criterios de aceptación:**
* **Consulta en BDD:** Filtra y obtiene los semestres con estado `FINALIZADO`, organizados en orden cronológico descendente.
* **Detalle:** Presenta la lista de semestres terminados, sus materias, créditos y promedio ponderado obtenido en cada periodo.
* **Vista Global:** Permite desplegar el detalle de cada semestre y consultar el promedio acumulado global de la carrera.

---

## Casos de Uso

### CU-01: Registrar usuario
| Elemento | Descripción |
| :--- | :--- |
| **Actor principal** | Estudiante |
| **Objetivo** | Crear una cuenta en el sistema |
| **Precondición** | El estudiante no debe tener una cuenta con el mismo correo |
| **Postcondición** | El usuario queda registrado |
| **Flujo principal** | 1. El estudiante selecciona “Registrarse”.<br>2. Ingresa sus datos.<br>3. El sistema valida la información.<br>4. El sistema verifica que el correo no exista.<br>5. El sistema guarda el usuario.<br>6. Muestra confirmación. |
| **Excepciones** | Datos incompletos, correo inválido, correo ya registrado o contraseña insegura |

### CU-02: Iniciar sesión
| Elemento | Descripción |
| :--- | :--- |
| **Actor principal** | Estudiante |
| **Objetivo** | Acceder a su información |
| **Precondición** | El estudiante debe estar registrado |
| **Postcondición** | El estudiante accede al panel principal |
| **Flujo principal** | 1. Ingresa correo y contraseña.<br>2. El sistema valida los datos.<br>3. El sistema crea la sesión.<br>4. Muestra el panel académico. |
| **Excepciones** | Credenciales incorrectas o cuenta inexistente |

### CU-03: Gestionar semestre
| Elemento | Descripción |
| :--- | :--- |
| **Actor principal** | Estudiante |
| **Objetivo** | Crear y administrar un semestre |
| **Precondición** | El estudiante debe haber iniciado sesión |
| **Postcondición** | El semestre queda registrado o actualizado |
| **Flujo principal** | 1. Selecciona “Nuevo semestre”.<br>2. Ingresa año, periodo y fechas.<br>3. El sistema valida los datos.<br>4. Guarda el semestre.<br>5. Muestra el semestre en la lista. |
| **Excepciones** | Fechas inválidas o semestre duplicado |

### CU-04: Gestionar materia
| Elemento | Descripción |
| :--- | :--- |
| **Actor principal** | Estudiante |
| **Objetivo** | Registrar una materia dentro de un semestre |
| **Precondición** | Debe existir un semestre seleccionado |
| **Postcondición** | La materia queda asociada al semestre |
| **Flujo principal** | 1. Selecciona un semestre.<br>2. Elige “Agregar materia”.<br>3. Ingresa nombre, identificador y créditos.<br>4. El sistema valida los datos.<br>5. Guarda la materia. |
| **Excepciones** | Datos incompletos, créditos inválidos o materia duplicada |

### CU-05: Gestionar actividad evaluativa
| Elemento | Descripción |
| :--- | :--- |
| **Actor principal** | Estudiante |
| **Objetivo** | Registrar las actividades de una materia |
| **Precondición** | Debe existir una materia |
| **Postcondición** | La actividad queda registrada |
| **Flujo principal** | 1. Selecciona una materia.<br>2. Elige “Agregar actividad”.<br>3. Ingresa tipo, porcentaje y fecha.<br>4. El sistema verifica que el porcentaje sea válido.<br>5. Guarda la actividad. |
| **Excepciones** | Porcentaje superior al permitido, datos incompletos o fecha inválida |

### CU-06: Registrar o modificar nota
| Elemento | Descripción |
| :--- | :--- |
| **Actor principal** | Estudiante |
| **Objetivo** | Registrar una nota y actualizar los cálculos |
| **Precondición** | Debe existir una actividad evaluativa |
| **Postcondición** | La nota queda guardada y se actualizan los promedios |
| **Flujo principal** | 1. Selecciona una actividad.<br>2. Ingresa o modifica la calificación.<br>3. El sistema valida el rango de la nota.<br>4. Guarda la calificación.<br>5. Recalcula la nota de la materia.<br>6. Recalcula el promedio semestral.<br>7. Actualiza las notificaciones relacionadas. |
| **Excepciones** | Nota fuera del rango permitido o actividad inexistente |

### CU-07: Calcular nota de materia
| Elemento | Descripción |
| :--- | :--- |
| **Actor principal** | Estudiante |
| **Objetivo** | Obtener la nota acumulada o definitiva |
| **Precondición** | La materia debe tener actividades registradas |
| **Postcondición** | Se muestra el resultado calculado |
| **Flujo principal** | 1. El sistema obtiene las actividades.<br>2. Multiplica cada nota por su porcentaje.<br>3. Suma los resultados.<br>4. Identifica el porcentaje pendiente.<br>5. Muestra la nota acumulada y el porcentaje restante. |
| **Excepciones** | Porcentajes incompletos o actividades sin calificación |

### CU-08: Calcular nota necesaria
| Elemento | Descripción |
| :--- | :--- |
| **Actor principal** | Estudiante |
| **Objetivo** | Saber qué nota necesita en actividades pendientes |
| **Precondición** | Debe existir una materia con porcentaje pendiente |
| **Postcondición** | Se muestra la nota necesaria para alcanzar el objetivo |
| **Flujo principal** | 1. El estudiante selecciona una materia.<br>2. Ingresa la nota objetivo.<br>3. El sistema calcula la nota acumulada.<br>4. Calcula el porcentaje restante.<br>5. Determina la nota requerida.<br>6. Informa si el objetivo es alcanzable. |
| **Excepciones** | No existen actividades pendientes o la nota objetivo está fuera del rango válido |

### CU-09: Calcular promedio semestral
| Elemento | Descripción |
| :--- | :--- |
| **Actor principal** | Estudiante |
| **Objetivo** | Consultar el promedio general del semestre |
| **Precondición** | Debe existir un semestre con materias registradas |
| **Postcondición** | Se muestra el promedio semestral |
| **Flujo principal** | 1. El estudiante selecciona un semestre.<br>2. El sistema obtiene las notas de las materias.<br>3. Consulta los créditos.<br>4. Calcula el promedio ponderado.<br>5. Muestra el resultado. |
| **Excepciones** | Materias sin nota definitiva o créditos no registrados |

### CU-10: Gestionar notificaciones
| Elemento | Descripción |
| :--- | :--- |
| **Actor principal** | Estudiante |
| **Actor secundario** | Sistema de notificaciones |
| **Objetivo** | Informar sobre actividades y cambios académicos |
| **Precondición** | Deben existir actividades con fechas o cambios en las notas |
| **Postcondición** | La notificación queda creada y disponible |
| **Flujo principal** | 1. El sistema revisa las fechas registradas.<br>2. Identifica actividades próximas o vencidas.<br>3. Crea una notificación.<br>4. La muestra al estudiante.<br>5. El estudiante puede marcarla como leída. |
| **Excepciones** | Fecha no registrada o notificación desactivada |

---

## Relaciones entre Casos de Uso (UML)

* **Registrar usuario** `«include»` Validar datos de registro.
* **Iniciar sesión** `«include»` Validar credenciales.
* **Registrar nota** `«include»`:
  * Validar nota.
  * Calcular nota de materia.
  * Calcular promedio semestral.
* **Registrar actividad** `«include»` Validar porcentaje.
* **Gestionar notificaciones** `«extend»`:
  * Registrar actividad.
  * Registrar nota.
  * Modificar fecha de entrega.
* **Calcular nota necesaria** utiliza el resultado de **Calcular nota de materia**.
* **Consultar historial académico** utiliza los semestres finalizados.

---


## **Conclusión**

**AlDía Poli** representa una solución integral y moderna a la dispersión de información y el cálculo manual que enfrentan los estudiantes en su día a día académico. Al centralizar la gestión de materias, proyectar las notas requeridas y automatizar las alertas mediante patrones de diseño robustos como **MVC** y **Observer**, el proyecto no solo optimiza el seguimiento del rendimiento académico, sino que ofrece una herramienta intuitiva, escalable y accesible desde cualquier dispositivo.