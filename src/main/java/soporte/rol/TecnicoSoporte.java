package soporte.rol;

import soporte.persona.PersonaUniversitaria;

import java.util.ArrayList;
import java.util.List;

/** ROL CONCRETO: técnico de soporte. Atiende y cierra solicitudes. */
public class TecnicoSoporte extends RolBase {

    private final String turno;
    private final List<String> solicitudesAtendidas = new ArrayList<>();

    public TecnicoSoporte(PersonaUniversitaria titular, String turno) {
        super(titular);
        this.turno = turno;
    }

    @Override
    public String nombreRol() {
        return "Técnico de soporte";
    }

    public String atenderSolicitud(String folio, String solucion) {
        solicitudesAtendidas.add(folio);
        return "✔ " + quien() + " (turno " + turno + ") cerró " + folio + ": " + solucion;
    }

    @Override
    public String resumenActividad() {
        return "Técnico del turno " + turno + ": " + solicitudesAtendidas.size()
                + " solicitud(es) atendida(s) " + solicitudesAtendidas;
    }
}
