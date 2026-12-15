package soporte.cliente;

import soporte.persona.PersonaUniversitaria;
import soporte.rol.Alumno;
import soporte.rol.CoordinadorLaboratorio;
import soporte.rol.Docente;
import soporte.rol.Rol;
import soporte.rol.TecnicoSoporte;

/**
 * CLIENTE: portal del sistema de soporte.
 *
 * Recibe siempre la MISMA persona y, para cada operación, CONSULTA si tiene el rol
 * necesario. Si lo tiene, le pide al objeto de rol que haga su trabajo; si no,
 * responde con un mensaje controlado.
 */
public class PortalSoporte {

    public void mostrarPerfil(PersonaUniversitaria persona) {
        System.out.println("    Perfil de " + persona.nombreCompleto() + " <" + persona.correo() + ">, id " + persona.id());
        if (persona.rolesActivos().isEmpty()) {
            System.out.println("      (sin roles activos)");
        }
        for (Rol rol : persona.rolesActivos()) {                // interfaz común: no importa el tipo
            System.out.println("      • " + rol.nombreRol() + " → " + rol.resumenActividad());
        }
    }

    public void reservarEquipo(PersonaUniversitaria persona, String laboratorio, String equipo, int horas) {
        System.out.println("    " + persona.obtenerRol(Alumno.class)
                .map(alumno -> alumno.reservarEquipo(laboratorio, equipo, horas))
                .orElseGet(() -> sinRol(persona, "Alumno", "reservar un equipo")));
    }

    public void atenderSolicitud(PersonaUniversitaria persona, String folio, String solucion) {
        System.out.println("    " + persona.obtenerRol(TecnicoSoporte.class)
                .map(tecnico -> tecnico.atenderSolicitud(folio, solucion))
                .orElseGet(() -> sinRol(persona, "Técnico de soporte", "atender " + folio)));
    }

    public void reservarLaboratorio(PersonaUniversitaria persona, String laboratorio, String materia, String horario) {
        System.out.println("    " + persona.obtenerRol(Docente.class)
                .map(docente -> docente.reservarLaboratorio(laboratorio, materia, horario))
                .orElseGet(() -> sinRol(persona, "Docente", "reservar " + laboratorio)));
    }

    public void aprobarMantenimiento(PersonaUniversitaria persona, String equipo, double costo) {
        System.out.println("    " + persona.obtenerRol(CoordinadorLaboratorio.class)
                .map(coordinador -> coordinador.aprobarMantenimiento(equipo, costo))
                .orElseGet(() -> sinRol(persona, "Coordinador", "aprobar mantenimientos")));
    }

    private static String sinRol(PersonaUniversitaria persona, String rol, String accion) {
        return "✖ " + persona.nombreCompleto() + " no tiene el rol " + rol + " activo: no puede " + accion;
    }
}
