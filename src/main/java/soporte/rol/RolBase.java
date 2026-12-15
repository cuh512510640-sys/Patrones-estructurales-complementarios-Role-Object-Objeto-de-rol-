package soporte.rol;

import soporte.persona.PersonaUniversitaria;

/**
 * Código común de los ROLES CONCRETOS: guarda la referencia al titular.
 * La identidad NO se copia en el rol; se pide siempre a la persona base.
 */
public abstract class RolBase implements Rol {

    private final PersonaUniversitaria titular;

    protected RolBase(PersonaUniversitaria titular) {
        if (titular == null) {
            throw new IllegalArgumentException("El rol necesita un titular");
        }
        this.titular = titular;
    }

    @Override
    public PersonaUniversitaria titular() {
        return titular;
    }

    /** Atajo para los mensajes: "Daniela Ramírez como Alumno". */
    protected String quien() {
        return titular.nombreCompleto() + " como " + nombreRol();
    }
}
