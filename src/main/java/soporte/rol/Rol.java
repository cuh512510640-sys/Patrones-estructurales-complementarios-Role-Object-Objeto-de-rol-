package soporte.rol;

import soporte.persona.PersonaUniversitaria;

/**
 * INTERFAZ COMÚN de los roles (ComponentRole).
 * Todos los roles la implementan; así la persona puede administrarlos y el
 * cliente puede recorrerlos sin conocer su tipo concreto.
 */
public interface Rol {

    /** Nombre del rol, por ejemplo "Alumno". */
    String nombreRol();

    /** La persona a la que pertenece el rol (la identidad común). */
    PersonaUniversitaria titular();

    /** Resumen de lo que la persona ha hecho con este rol. */
    String resumenActividad();
}
