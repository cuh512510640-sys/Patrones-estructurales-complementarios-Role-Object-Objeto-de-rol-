package soporte.persona;

import soporte.rol.Rol;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * ENTIDAD BASE (núcleo / ComponentCore).
 *
 * Guarda la IDENTIDAD común de la persona (id, nombre, correo), que no cambia
 * aunque cambien sus roles, y ADMINISTRA los objetos de rol que tiene activos.
 * No existe ninguna subclase de esta clase: las responsabilidades opcionales
 * viven en los objetos de rol.
 */
public final class PersonaUniversitaria {

    private final String id;
    private final String nombreCompleto;
    private final String correo;
    private final Map<Class<? extends Rol>, Rol> roles = new LinkedHashMap<>();

    public PersonaUniversitaria(String id, String nombreCompleto, String correo) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("La persona necesita un identificador");
        }
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
    }

    public String id() {
        return id;
    }

    public String nombreCompleto() {
        return nombreCompleto;
    }

    public String correo() {
        return correo;
    }

    // --------------------------------------------------- administración de roles

    /** Asigna un rol. Cada tipo de rol se puede tener una sola vez. */
    public void agregarRol(Rol rol) {
        if (rol == null || rol.titular() != this) {
            throw new IllegalArgumentException("El rol debe pertenecer a " + nombreCompleto);
        }
        if (roles.containsKey(rol.getClass())) {
            throw new IllegalStateException(nombreCompleto + " ya tiene el rol " + rol.nombreRol());
        }
        roles.put(rol.getClass(), rol);
    }

    /** Quita un rol. Devuelve false si la persona no lo tenía. */
    public boolean quitarRol(Class<? extends Rol> tipo) {
        return roles.remove(tipo) != null;
    }

    public boolean tieneRol(Class<? extends Rol> tipo) {
        return roles.containsKey(tipo);
    }

    /** Consulta un rol por su tipo. Vacío si la persona no lo tiene activo. */
    public <R extends Rol> Optional<R> obtenerRol(Class<R> tipo) {
        return Optional.ofNullable(tipo.cast(roles.get(tipo)));
    }

    public List<Rol> rolesActivos() {
        return Collections.unmodifiableList(new ArrayList<>(roles.values()));
    }

    @Override
    public String toString() {
        List<String> nombres = new ArrayList<>();
        roles.values().forEach(rol -> nombres.add(rol.nombreRol()));
        return nombreCompleto + " (" + id + ") roles: " + (nombres.isEmpty() ? "ninguno" : String.join(", ", nombres));
    }
}
