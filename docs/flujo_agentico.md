# Flujo agéntico — Role Object

Este documento describe el flujo de trabajo asistido por inteligencia artificial que se usó para construir el caso de uso, y la validación humana que hizo el equipo.

## 1. Objetivo

Construir, con apoyo de un agente de IA, un caso de uso en Java del proyecto personal (**Sistema de Gestión de Soporte Técnico para Laboratorios de Informática**) que aplique el patrón **Role Object**. Una misma persona de la comunidad universitaria debe poder tener varios roles activos (alumna, técnica, docente, coordinador). Esos roles se agregan y se quitan en tiempo de ejecución, sin subclases y sin perder la identidad.

## 2. Entradas

| Entrada | Descripción |
|---|---|
| Instrucciones de la actividad | Caso de uso, criterios de aceptación y entregables publicados en Classroom |
| SRS v0.1 del proyecto personal | Actores del sistema: alumnos, técnicos, docentes y coordinadores de laboratorio |
| Infografía de referencia | Material del docente sobre Role Object |
| Proyectos anteriores de patrones | Mismas convenciones de estructura, README, UML y documentación |
| Convenciones del equipo | Nombres, variables y mensajes en español; código organizado en carpetas; Java 17 |

## 3. Agentes y herramientas utilizadas

| Herramienta | Uso en el flujo |
|---|---|
| **Claude (asistente de IA, modo agente)** | Diseño de la entidad base y de los roles, generación de código, diagramas, infografía, documentación y publicación en GitHub |
| **OpenJDK 21 (javac / java)** | Compilación y ejecución del programa |
| **Graphviz** | Generación del diagrama de clases en SVG |
| **Matplotlib (Python)** | Generación del diagrama de secuencia en SVG y de la infografía PNG |
| **Git / GitHub** | Control de versiones y publicación del repositorio |

## 4. Pasos del flujo

```
[Instrucciones] → 1. Análisis → 2. Diseño → 3. Código → 4. Ejecución → 5. UML (SVG) → 6. Infografía y documentación → 7. Revisión humana → 8. Publicación
```

1. **Análisis del problema.** Se identificaron los actores del SRS que pueden coincidir en una misma persona. También se identificó que los roles cambian con el tiempo, por ejemplo cuando termina un servicio social.
2. **Diseño.** El agente propuso:
   - Una entidad `PersonaUniversitaria` **final** que guarda la identidad y un mapa de roles indexado por tipo.
   - La interfaz `Rol` con una base abstracta que guarda al titular.
   - Cuatro roles concretos, cada uno con sus propios datos y su operación.
   - Un cliente que consulta los roles con `Optional`.
   - Reglas en `agregarRol`: no se repite un rol y el rol debe pertenecer a esa persona.
3. **Generación del código.** El agente escribió las clases en las carpetas `persona`, `rol` y `cliente`, más `Principal` con siete demostraciones.
4. **Ejecución.** Se compiló con `javac` y se ejecutó `Principal`. Se comprobaron estos puntos:
   - Los dos roles de Daniela comparten el mismo titular (`==` da `true`).
   - Cada rol ejecuta su operación.
   - Quitar un rol no afecta la identidad ni a los demás roles.
   
   Como ajuste, en el cliente se cambió `orElse` por `orElseGet` para que el mensaje de "sin rol" solo se construya cuando hace falta.
5. **Diagramas UML en SVG.** El agente generó dos diagramas:
   - `diagrama_clases.svg`, con los roles del patrón y la relación de titular.
   - `diagrama_secuencia.svg`, con la asignación, la operación de cada rol y la eliminación del rol de técnica.
6. **Infografía y documentación.** El agente elaboró `infografia_patron.png` y redactó el `README.md` (que incluye la comparación con Strategy) y este documento.
7. **Revisión humana** (ver sección 6).
8. **Publicación.** Se hizo commit y se subió al repositorio de GitHub; la URL se entregó en Classroom.

## 5. Archivos generados

| Archivo | Contenido |
|---|---|
| `src/main/java/soporte/persona/PersonaUniversitaria.java` | Entidad base |
| `src/main/java/soporte/rol/Rol.java` | Interfaz común de los roles |
| `src/main/java/soporte/rol/RolBase.java` | Base abstracta de los roles |
| `src/main/java/soporte/rol/Alumno.java` | Rol concreto |
| `src/main/java/soporte/rol/TecnicoSoporte.java` | Rol concreto |
| `src/main/java/soporte/rol/Docente.java` | Rol concreto |
| `src/main/java/soporte/rol/CoordinadorLaboratorio.java` | Rol concreto |
| `src/main/java/soporte/cliente/PortalSoporte.java` | Cliente |
| `src/main/java/soporte/Principal.java` | Demostración ejecutable |
| `pom.xml` | Configuración Maven opcional |
| `README.md` | Documentación principal |
| `docs/uml/diagrama_clases.svg` | Diagrama de clases |
| `docs/uml/diagrama_secuencia.svg` | Diagrama de secuencia |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/flujo_agentico.md` | Este documento |

## 6. Validación humana

El equipo revisó y aprobó cada resultado del agente antes de publicarlo:

| Punto revisado | Cómo se validó | Resultado |
|---|---|---|
| La entidad base conserva la identidad y administra los roles | `PersonaUniversitaria` tiene id, nombre y correo `final`, y métodos para agregar, quitar, consultar y listar roles | ✅ Aprobado |
| Los roles implementan una interfaz común | Los 4 roles extienden `RolBase`, que implementa `Rol`; `mostrarPerfil` los recorre sin conocer su tipo | ✅ Aprobado |
| Agregar o quitar roles no exige subclases de la entidad | `PersonaUniversitaria` es `final`; salida [6] | ✅ Aprobado |
| Una misma persona combina dos roles y ejecuta la operación de cada uno | Salidas [3] y [4]: reserva como alumna, cierra solicitudes como técnica, mismo titular | ✅ Aprobado |
| El README explica cómo asignar y consultar roles y la diferencia con Strategy | Lectura y discusión en equipo de la sección 2 del README | ✅ Aprobado |
| Nombres, variables y mensajes en español | Revisión manual de todo el código | ✅ Aprobado |
| Los diagramas UML coinciden con el código | Se comparó cada clase, método y relación con el código fuente | ✅ Aprobado |
| Infografía | El equipo revisó el contenido y ajustó la redacción | ✅ Aprobado |

**Decisiones tomadas por el equipo (no por el agente):**
- Usar a los actores del SRS como roles.
- Indexar los roles por tipo y permitir solo un rol de cada tipo.
- Usar `Optional` para obligar al cliente a considerar el caso en que la persona no tenga el rol.
- Fijar los límites de ejemplo (2 h por reserva, aprobaciones de hasta $5,000).
- Aprobar la versión final antes de subirla.
