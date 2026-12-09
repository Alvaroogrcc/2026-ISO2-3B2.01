package es.sescam.servidor.aceptacion;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Datos de apoyo compartidos por las pruebas de aceptación de los casos de uso.
 */
final class SoporteAceptacion {

    private SoporteAceptacion() {
    }

    static Usuario usuario(String id, Rol... roles) {
        return new Usuario(id, id, id, roles(roles));
    }

    static Usuario usuarioConDni(String id, String dni, Rol... roles) {
        return new Usuario(id, id, id, dni, roles(roles));
    }

    private static Set<Rol> roles(Rol... roles) {
        Set<Rol> conjunto = EnumSet.noneOf(Rol.class);
        if (roles != null) {
            for (Rol rol : roles) {
                conjunto.add(rol);
            }
        }
        return conjunto;
    }

    static Paciente paciente(Long id, String dni) {
        Paciente p = new Paciente();
        p.setId(id);
        p.setNombre("Paciente");
        p.setApellidos("Prueba");
        p.setDni(dni);
        p.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        p.setNumeroHistoriaClinica("NHC-" + (id == null ? dni : id));
        return p;
    }

    static Doctor doctor(Long id, String dni) {
        Doctor d = new Doctor();
        d.setId(id);
        d.setNombre("Doctor");
        d.setApellidos("Prueba");
        d.setDni(dni);
        d.setEspecialidad("Radiologia");
        d.setNumeroColegiado("COL-" + id);
        return d;
    }
}
