package soporte.rol;

import soporte.persona.PersonaUniversitaria;

import java.util.ArrayList;
import java.util.List;

/** ROL CONCRETO: alumno. Puede reservar un equipo de laboratorio (máximo 2 h por reserva). */
public class Alumno extends RolBase {

    private static final int HORAS_MAXIMAS = 2;

    private final String matricula;
    private final String carrera;
    private final List<String> reservas = new ArrayList<>();

    public Alumno(PersonaUniversitaria titular, String matricula, String carrera) {
        super(titular);
        this.matricula = matricula;
        this.carrera = carrera;
    }

    @Override
    public String nombreRol() {
        return "Alumno";
    }

    public String reservarEquipo(String laboratorio, String equipo, int horas) {
        if (horas < 1 || horas > HORAS_MAXIMAS) {
            return "✖ " + quien() + ": un alumno puede reservar de 1 a " + HORAS_MAXIMAS + " h (pidió " + horas + " h)";
        }
        String reserva = laboratorio + "/" + equipo + " por " + horas + " h";
        reservas.add(reserva);
        return "✔ " + quien() + " (matrícula " + matricula + ") reservó " + reserva;
    }

    @Override
    public String resumenActividad() {
        return "Alumno de " + carrera + ", matrícula " + matricula + ": " + reservas.size() + " reserva(s) " + reservas;
    }
}
