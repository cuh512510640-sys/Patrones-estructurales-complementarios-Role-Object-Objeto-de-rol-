package soporte.rol;

import soporte.persona.PersonaUniversitaria;

import java.util.ArrayList;
import java.util.List;

/** ROL CONCRETO: docente. Reserva un laboratorio completo para impartir clase. */
public class Docente extends RolBase {

    private final String departamento;
    private final List<String> clasesReservadas = new ArrayList<>();

    public Docente(PersonaUniversitaria titular, String departamento) {
        super(titular);
        this.departamento = departamento;
    }

    @Override
    public String nombreRol() {
        return "Docente";
    }

    public String reservarLaboratorio(String laboratorio, String materia, String horario) {
        String clase = materia + " en " + laboratorio + " (" + horario + ")";
        clasesReservadas.add(clase);
        return "✔ " + quien() + " reservó " + clase;
    }

    @Override
    public String resumenActividad() {
        return "Docente de " + departamento + ": " + clasesReservadas.size() + " clase(s) " + clasesReservadas;
    }
}
