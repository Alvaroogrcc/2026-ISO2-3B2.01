package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.ParametrosMaestrosRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.ParametrosMaestrosServiceImpl;

/**
 * Aceptación CU-17: configuración de parámetros maestros.
 */
class CU17ParametrosMaestrosAceptacionTest {

    private ParametrosMaestrosServiceImpl servicio;
    private Usuario administrador;

    @BeforeEach
    void setUp() {
        AuditoriaStub auditoria = new AuditoriaStub();
        servicio = new ParametrosMaestrosServiceImpl(new ParametrosMaestrosRepositoryMemoria(), auditoria);
        administrador = SoporteAceptacion.usuario("u-admin-1", Rol.ADMINISTRADOR_SISTEMA);
    }

    @Test
    void administradorConfiguraCatalogoYHorarios() {
        TipoPrueba creado = servicio.crearTipoPrueba(administrador, tipoPruebaValido());
        assertNotNull(creado.getId());
        assertEquals(1, servicio.listarTiposPrueba(administrador).size());

        TipoPrueba datos = tipoPruebaValido();
        datos.setNombre("Rx Torax actualizada");
        TipoPrueba editado = servicio.actualizarTipoPrueba(administrador, creado.getId(), datos);
        assertEquals("Rx Torax actualizada", editado.getNombre());

        HorarioAtencion horario = servicio.crearHorario(administrador, horarioValido());
        assertNotNull(horario.getId());
        assertEquals(1, servicio.listarHorarios(administrador).size());
    }

    @Test
    void unicoElAdministradorDelSistemaPuedeConfigurar() {
        Usuario medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);
        assertThrows(SecurityException.class, () -> servicio.crearTipoPrueba(medico, tipoPruebaValido()));
        assertThrows(SecurityException.class, () -> servicio.listarHorarios(medico));
    }

    private TipoPrueba tipoPruebaValido() {
        return new TipoPrueba(null, "Rx Torax", Modalidad.RX, "Sala de radiografia", 15,
                "No requiere preparacion", false, false, "No aplica", Prioridad.ORDINARIA, true);
    }

    private HorarioAtencion horarioValido() {
        return new HorarioAtencion(null, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, true);
    }
}
