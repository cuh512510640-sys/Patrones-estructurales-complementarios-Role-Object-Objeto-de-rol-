package soporte.rol;

import soporte.persona.PersonaUniversitaria;

import java.util.ArrayList;
import java.util.List;

/**
 * ROL CONCRETO: coordinador de un laboratorio.
 * Aprueba mantenimientos de hasta $5,000; los más caros los turna a dirección.
 */
public class CoordinadorLaboratorio extends RolBase {

    private static final double LIMITE_APROBACION = 5000;

    private final String laboratorio;
    private final List<String> aprobaciones = new ArrayList<>();

    public CoordinadorLaboratorio(PersonaUniversitaria titular, String laboratorio) {
        super(titular);
        this.laboratorio = laboratorio;
    }

    @Override
    public String nombreRol() {
        return "Coordinador de " + laboratorio;
    }

    public String aprobarMantenimiento(String equipo, double costo) {
        if (costo > LIMITE_APROBACION) {
            return String.format("⚠ %s: el mantenimiento de %s ($%,.2f) supera $%,.2f; se turna a dirección",
                    quien(), equipo, costo, LIMITE_APROBACION);
        }
        aprobaciones.add(equipo);
        return String.format("✔ %s aprobó el mantenimiento de %s por $%,.2f", quien(), equipo, costo);
    }

    @Override
    public String resumenActividad() {
        return "Coordina " + laboratorio + ": " + aprobaciones.size() + " mantenimiento(s) aprobado(s) " + aprobaciones;
    }
}
