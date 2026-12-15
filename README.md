# Patrón Role Object: roles de la comunidad universitaria

Este es un caso de uso del proyecto personal **Sistema de Gestión de Soporte Técnico para Laboratorios de Informática** (Centro Universitario Hidalguense), implementado en Java con el patrón **Role Object** (Objeto de rol).

---

## 1. Problema y caso de uso

### Problema
En el sistema de soporte participan personas que cumplen **papeles distintos**, y esos papeles **se combinan y cambian con el tiempo**:

- Un **alumno** reserva equipos para practicar.
- Un **técnico de soporte** atiende y cierra solicitudes.
- Un **docente** reserva laboratorios completos para dar clase.
- Un **coordinador** aprueba los mantenimientos de su laboratorio.

Ejemplos reales del centro: Daniela es **alumna** y además **técnica becaria** de servicio social, y el Mtro. Roberto es **docente** y además **coordinador del LAB-2**. Cuando Daniela termina su servicio social deja de ser técnica, pero sigue siendo la misma persona y sigue siendo alumna.

Con herencia, cada combinación necesitaría una subclase (`AlumnoTecnico`, `DocenteCoordinador`, …). Con 4 roles eso son **2⁴ − 1 = 15 subclases**. Además, un objeto **no puede cambiar de clase** en Java, así que para quitar un rol habría que crear otra persona. Eso duplica su identidad y pierde su historial.

### Caso de uso: *Ejercer los roles de una persona en el portal de soporte*
- **Actores:** personas de la comunidad universitaria, a través del portal de soporte.
- **Flujo principal:**
  1. Se registra a la persona con su identidad (id, nombre, correo).
  2. Se le asignan uno o más roles.
  3. Para cada operación, el portal consulta si la persona tiene el rol necesario y, si lo tiene, el objeto de rol la ejecuta.
- **Flujos alternos:**
  - La persona no tiene el rol: el portal responde con un mensaje controlado.
  - Se quita un rol: la persona conserva su identidad y sus demás roles.
  - Se intenta asignar un rol repetido o un rol de otra persona: se rechaza.

---

## 2. Patrón aplicado: Role Object

> La entidad base guarda la identidad común. Las responsabilidades opcionales se modelan como **objetos de rol** separados, que se agregan y se quitan en tiempo de ejecución.

| Rol del patrón | Clase | Responsabilidad |
|---|---|---|
| **Entidad base** (núcleo, *ComponentCore*) | `persona/PersonaUniversitaria` (`final`, sin subclases) | Guarda la identidad (`id`, `nombreCompleto`, `correo`) y **administra** los roles activos: `agregarRol`, `quitarRol`, `tieneRol`, `obtenerRol` y `rolesActivos`. |
| **Interfaz común de rol** (*ComponentRole*) | `rol/Rol` | `nombreRol()`, `titular()` y `resumenActividad()`. Todos los roles la implementan. |
| **Base de los roles** | `rol/RolBase` (abstracta) | Guarda la referencia al **titular**. La identidad no se copia: siempre se pide a la persona. |
| **Roles concretos** | `rol/Alumno`, `rol/TecnicoSoporte`, `rol/Docente`, `rol/CoordinadorLaboratorio` | Cada uno tiene **sus datos** (matrícula, turno, departamento, laboratorio) y **su operación** (`reservarEquipo`, `atenderSolicitud`, `reservarLaboratorio`, `aprobarMantenimiento`). |
| **Cliente** | `cliente/PortalSoporte` | Consulta el rol que necesita y le pide que haga su trabajo. |

### Cómo cumple los criterios de aceptación
- **La entidad base conserva su identidad y administra roles con una interfaz común.** `PersonaUniversitaria` guarda un `Map<Class, Rol>`, y todos los roles implementan `Rol`. En la parte [4] del programa se comprueba que `alumna.titular() == tecnica.titular()` da `true`: los dos roles apuntan al **mismo objeto** (id P-0007).
- **Cada rol encapsula su comportamiento, y agregar o quitar un rol no exige subclases.** `PersonaUniversitaria` es `final`. Las reglas de cada rol viven dentro del rol: el alumno reserva de 1 a 2 h y el coordinador aprueba hasta $5,000.
- **Una misma entidad combina al menos dos roles y ejecuta la operación de cada uno** (salida del programa):

  | Persona | Rol | Operación | Resultado |
  |---|---|---|---|
  | Daniela (P-0007) | Alumno | `reservarEquipo("LAB-1", "PC-07", 2)` | ✔ reservó LAB-1/PC-07 por 2 h |
  | Daniela (P-0007) | Técnico de soporte | `atenderSolicitud("SOL-1001", …)` | ✔ cerró SOL-1001 |
  | Mtro. Roberto (P-0012) | Docente | `reservarLaboratorio("LAB-2", …)` | ✔ reservó Estructuras de datos |
  | Mtro. Roberto (P-0012) | Coordinador de LAB-2 | `aprobarMantenimiento("PRY-01", 1800)` | ✔ aprobado |

  Después, en la parte [6], se quita el rol de técnica a Daniela. El intento de atender `SOL-1003` responde *"no tiene el rol Técnico de soporte activo"*, y ella **sigue reservando como alumna** con la misma identidad.

### ¿Cómo se asignan y consultan los roles?

**Asignar:** se crea el objeto de rol indicando a su titular y se agrega a la persona.
```java
PersonaUniversitaria daniela = new PersonaUniversitaria("P-0007", "Daniela Ramírez", "daniela.ramirez@cuh.edu.mx");
daniela.agregarRol(new Alumno(daniela, "20231045", "Ingeniería de Software"));
daniela.agregarRol(new TecnicoSoporte(daniela, "vespertino"));
```
`agregarRol` valida dos cosas:
1. El rol debe pertenecer a esa persona (`rol.titular() == this`).
2. La persona no puede tener dos veces el mismo tipo de rol.

**Consultar:** el rol se busca **por su tipo**.
```java
daniela.tieneRol(TecnicoSoporte.class);              // true / false
daniela.obtenerRol(Alumno.class)                     // Optional<Alumno>
       .map(alumno -> alumno.reservarEquipo("LAB-1", "PC-07", 2))
       .orElseGet(() -> "no tiene el rol Alumno");
daniela.rolesActivos();                              // List<Rol>: recorrido por la interfaz común
```
`obtenerRol` devuelve un `Optional`, así el cliente está **obligado** a considerar el caso en que la persona no tenga el rol.

**Quitar:** `daniela.quitarRol(TecnicoSoporte.class)` devuelve `true` si lo tenía. La persona y sus otros roles no cambian.

### Diferencia entre Role Object y Strategy

| | **Role Object** | **Strategy** |
|---|---|---|
| **Propósito** | Agregar **responsabilidades opcionales** (papeles) a una entidad | **Intercambiar el algoritmo** con el que se hace una misma tarea |
| **¿Cuántos a la vez?** | **Varios** roles activos al mismo tiempo (alumna **y** técnica) | **Una** estrategia en uso para esa tarea |
| **Interfaz** | Cada rol tiene **operaciones distintas** (`reservarEquipo` ≠ `atenderSolicitud`); la interfaz común solo sirve para administrarlos | Todas las estrategias implementan **la misma operación** con otro algoritmo (por ejemplo, `calcularPrioridad()` por antigüedad o por urgencia) |
| **Estado** | El rol tiene **datos propios** de ese papel (matrícula, turno, historial) | La estrategia normalmente no guarda datos de la entidad |
| **Pregunta que responde** | "¿**Qué puede hacer** esta persona ahora?" | "¿**Cómo** se hace esta tarea?" |
| **Cliente** | Pregunta si existe el rol (`obtenerRol`) antes de usarlo | Llama siempre a la misma operación; no le importa cuál estrategia está puesta |

Por ejemplo, si el sistema calculara el tiempo de atención de una solicitud "por prioridad" o "por tipo de equipo", sería **Strategy**: hay una sola tarea y se cambia el cálculo. Que Daniela sea alumna y técnica a la vez, con datos y acciones diferentes para cada papel, es **Role Object**.

---

## 3. Estructura de carpetas

```
Patrones-estructurales-complementarios-Role-Object-Objeto-de-rol-/
├── README.md
├── pom.xml
├── .gitignore
├── docs/
│   ├── flujo_agentico.md
│   ├── infografia_patron.png
│   └── uml/
│       ├── diagrama_clases.svg
│       └── diagrama_secuencia.svg
└── src/main/java/soporte/
    ├── Principal.java                      ← demostración ejecutable
    ├── persona/
    │   └── PersonaUniversitaria.java       ← Entidad base (identidad + administración de roles)
    ├── rol/
    │   ├── Rol.java                        ← Interfaz común de los roles
    │   ├── RolBase.java                    ← Base abstracta (referencia al titular)
    │   ├── Alumno.java                     ← Rol concreto
    │   ├── TecnicoSoporte.java             ← Rol concreto
    │   ├── Docente.java                    ← Rol concreto
    │   └── CoordinadorLaboratorio.java     ← Rol concreto
    └── cliente/
        └── PortalSoporte.java              ← Cliente
```

---

## 4. Requisitos

- **Java 17** o superior (JDK). Se probó con OpenJDK 21.
- No necesita dependencias externas, base de datos ni conexión a red.
- Maven es opcional.

---

## 5. Instrucciones para ejecutar

### Opción A: solo con el JDK
```bash
git clone https://github.com/cuh512510640-sys/Patrones-estructurales-complementarios-Role-Object-Objeto-de-rol-.git
cd Patrones-estructurales-complementarios-Role-Object-Objeto-de-rol-

# Compilar
javac -encoding UTF-8 -d out $(find src -name "*.java")

# Ejecutar
java -cp out soporte.Principal
```

En Windows (PowerShell):
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out soporte.Principal
```

### Opción B: con Maven
```bash
mvn -q compile
java -cp target/classes soporte.Principal
```

### Salida esperada (resumen)
```
[1] Daniela (P-0007): sin roles activos
[2] Roles: Alumno, Técnico de soporte
[3] ✔ reservó LAB-1/PC-07 por 2 h · ✖ 4 h excede el límite · ✔ cerró SOL-1001 y SOL-1002 · ✖ no es coordinadora
[4] alumna.titular() == técnica.titular() → true (id P-0007)
[5] Mtro. Roberto: docente y coordinador del LAB-2 (aprueba $1,800; turna $18,500 a dirección)
[6] Se quita el rol Técnico: ya no atiende SOL-1003, pero sigue reservando como alumna
[7] Se rechazan el rol repetido y el rol de otra persona; 1 entidad + 4 roles en vez de 15 subclases
```

---

## 6. Documentación adicional

- Diagrama de clases: [`docs/uml/diagrama_clases.svg`](docs/uml/diagrama_clases.svg)
- Diagrama de secuencia: [`docs/uml/diagrama_secuencia.svg`](docs/uml/diagrama_secuencia.svg)
- Infografía: [`docs/infografia_patron.png`](docs/infografia_patron.png)
- Flujo agéntico: [`docs/flujo_agentico.md`](docs/flujo_agentico.md)
