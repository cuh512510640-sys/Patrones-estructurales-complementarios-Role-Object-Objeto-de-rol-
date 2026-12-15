package soporte;

import soporte.cliente.PortalSoporte;
import soporte.persona.PersonaUniversitaria;
import soporte.rol.Alumno;
import soporte.rol.CoordinadorLaboratorio;
import soporte.rol.Docente;
import soporte.rol.TecnicoSoporte;

/**
 * Punto de entrada. Una misma persona combina varios roles; los roles se
 * agregan y se quitan en tiempo de ejecución sin crear subclases.
 */
public class Principal {

    public static void main(String[] args) {
        System.out.println("=== Sistema de Gestión de Soporte Técnico - Patrón Role Object ===");
        System.out.println("=== Roles de las personas de la comunidad universitaria ===\n");
        PortalSoporte portal = new PortalSoporte();

        System.out.println("[1] La entidad base guarda solo la identidad");
        PersonaUniversitaria daniela = new PersonaUniversitaria("P-0007", "Daniela Ramírez", "daniela.ramirez@cuh.edu.mx");
        portal.mostrarPerfil(daniela);
        System.out.println();

        System.out.println("[2] Se le asignan DOS roles a la misma persona: alumna y técnica becaria");
        daniela.agregarRol(new Alumno(daniela, "20231045", "Ingeniería de Software"));
        daniela.agregarRol(new TecnicoSoporte(daniela, "vespertino"));
        System.out.println("    " + daniela);
        System.out.println("    ¿Es alumna? " + daniela.tieneRol(Alumno.class)
                + " | ¿Es técnica? " + daniela.tieneRol(TecnicoSoporte.class)
                + " | ¿Es docente? " + daniela.tieneRol(Docente.class));
        System.out.println();

        System.out.println("[3] Cada rol ejecuta SU operación sobre la misma persona");
        portal.reservarEquipo(daniela, "LAB-1", "PC-07", 2);
        portal.reservarEquipo(daniela, "LAB-1", "PC-03", 4);
        portal.atenderSolicitud(daniela, "SOL-1001", "se reemplazó el cable VGA del monitor");
        portal.atenderSolicitud(daniela, "SOL-1002", "se limpió el lente del proyector");
        portal.aprobarMantenimiento(daniela, "PC-07", 1200);
        System.out.println();

        System.out.println("[4] Misma identidad: los dos roles apuntan al MISMO objeto base");
        Alumno comoAlumna = daniela.obtenerRol(Alumno.class).orElseThrow();
        TecnicoSoporte comoTecnica = daniela.obtenerRol(TecnicoSoporte.class).orElseThrow();
        System.out.println("    alumna.titular() == técnica.titular() → " + (comoAlumna.titular() == comoTecnica.titular())
                + "  (id " + comoAlumna.titular().id() + ")");
        portal.mostrarPerfil(daniela);
        System.out.println();

        System.out.println("[5] Otra persona con otra combinación: docente y coordinador del LAB-2");
        PersonaUniversitaria roberto = new PersonaUniversitaria("P-0012", "Mtro. Roberto Lara", "roberto.lara@cuh.edu.mx");
        roberto.agregarRol(new Docente(roberto, "Sistemas Computacionales"));
        roberto.agregarRol(new CoordinadorLaboratorio(roberto, "LAB-2"));
        portal.reservarLaboratorio(roberto, "LAB-2", "Estructuras de datos", "lunes 9:00-11:00");
        portal.aprobarMantenimiento(roberto, "PRY-01", 1800);
        portal.aprobarMantenimiento(roberto, "servidor del LAB-2", 18500);
        portal.mostrarPerfil(roberto);
        System.out.println();

        System.out.println("[6] Quitar un rol: Daniela termina su servicio como técnica");
        System.out.println("    quitarRol(TecnicoSoporte) → " + daniela.quitarRol(TecnicoSoporte.class));
        portal.atenderSolicitud(daniela, "SOL-1003", "revisar red del LAB-1");
        portal.reservarEquipo(daniela, "LAB-2", "PC-05", 1);
        System.out.println("    La identidad no cambió: " + daniela);
        System.out.println();

        System.out.println("[7] Reglas de la administración de roles");
        try {
            daniela.agregarRol(new Alumno(daniela, "20231045", "Ingeniería de Software"));
        } catch (IllegalStateException e) {
            System.out.println("    Rechazado: " + e.getMessage());
        }
        try {
            daniela.agregarRol(new Docente(roberto, "Sistemas Computacionales"));
        } catch (IllegalArgumentException e) {
            System.out.println("    Rechazado: " + e.getMessage());
        }
        System.out.println("    Sin el patrón harían falta subclases por combinación de 4 roles: 2^4 - 1 = 15");
        System.out.println("    (AlumnoTecnico, DocenteCoordinador, ...). Con Role Object: 1 entidad + 4 roles.");
    }
}
