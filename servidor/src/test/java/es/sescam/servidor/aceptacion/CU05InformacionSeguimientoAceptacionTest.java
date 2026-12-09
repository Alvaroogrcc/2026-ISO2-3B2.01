package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.catalogo.CatalogoPruebasStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.InformacionSeguimiento;
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Periodicidad;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.repository.ParametrosMaestrosRepositoryMemoria;
import es.sescam.servidor.repository.ReglaSeguimientoRepositoryMemoria;
import es.sescam.servidor.repository.SeguimientoRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.InformacionSeguimientoService;
import es.sescam.servidor.service.InformacionSeguimientoServiceImpl;
import es.sescam.servidor.service.SeguimientoService;
import es.sescam.servidor.service.SeguimientoServiceImpl;

/**
 * Aceptación CU-05: consulta de la información de seguimiento y revisiones.
 */
class CU05InformacionSeguimientoAceptacionTest {

    private static final LocalDate INICIO = LocalDate.of(2027, 1, 11);

    private SeguimientoService seguimientoService;
    private InformacionSeguimientoService informacionService;
    private PacienteRepositoryMemoria pacientes;
    private SolicitudPrueba solicitud;
    private Paciente paciente;
    private Usuario medico;
    private Usuario administrativo;
    private Usuario usuarioPaciente;

    @BeforeEach
    void setUp() {
        AuditoriaStub auditoria = new AuditoriaStub();
        CitaRepositoryMemoria citas = new CitaRepositoryMemoria();
        ReglaSeguimientoRepositoryMemoria reglas = new ReglaSeguimientoRepositoryMemoria();
        SeguimientoRepositoryMemoria seguimientos = new SeguimientoRepositoryMemoria();
        SolicitudPruebaRepositoryMemoria solicitudes = new SolicitudPruebaRepositoryMemoria();
        pacientes = new PacienteRepositoryMemoria();
        ParametrosMaestrosRepositoryMemoria parametros =
                new ParametrosMaestrosRepositoryMemoria();

        seguimientoService = new SeguimientoServiceImpl(reglas, seguimientos, solicitudes, citas,
                auditoria);
        informacionService = new InformacionSeguimientoServiceImpl(seguimientos, reglas,
                pacientes, new CatalogoPruebasStub(), parametros, auditoria);

        paciente = pacientes.save(new Paciente(null, "Ana", "Lopez", "00000001A",
                LocalDate.of(1980, 1, 15), "600000001", "paciente@example.invalid",
                "Calle Ficticia, 1", "HC-DEMO-0001"));
        Doctor doctor = SoporteAceptacion.doctor(1L, "00000002B");
        TipoPrueba tipo = new TipoPrueba(1L, "Radiografía de tórax", Modalidad.RX, "Sala RX-1",
                10, "No requiere preparación previa.", false, false,
                "Sin requisitos especiales", Prioridad.ORDINARIA, true);

        solicitud = solicitudes.save(new SolicitudPrueba(null, Instant.now(),
                Prioridad.ORDINARIA, "Indicación clínica ficticia",
                "Justificación clínica ficticia", EstadoSolicitud.PENDIENTE,
                paciente, doctor, tipo, false, null, false, false, "v1", "medico-demo"));

        medico = SoporteAceptacion.usuarioConDni("u-med-1", "00000002B", Rol.MEDICO);
        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
        usuarioPaciente = SoporteAceptacion.usuarioConDni("u-pac-1", "00000001A", Rol.PACIENTE);
    }

    @Test
    void elPacienteConsultaSusSeguimientosRevisionesYRecomendaciones() {
        seguimientoService.programar(medico, solicitud.getId(), Periodicidad.SEMANAL, 2, INICIO);

        List<InformacionSeguimiento> seguimientos =
                informacionService.listarMisSeguimientos(usuarioPaciente);

        assertEquals(2, seguimientos.size());
        assertEquals(INICIO, seguimientos.get(0).getFechaPrevista());
        assertEquals(EstadoSeguimiento.PENDIENTE, seguimientos.get(0).getEstado());
        assertEquals("Radiografía de tórax", seguimientos.get(0).getTipoPruebaNombre());
        assertEquals("No requiere preparación previa. Sin requisitos especiales",
                seguimientos.get(0).getRecomendaciones());
        assertEquals(2, informacionService.listarRevisionesProgramadas(usuarioPaciente).size());

        InformacionSeguimiento detalle = informacionService.obtenerDetalle(usuarioPaciente,
                seguimientos.get(0).getSeguimientoId());
        assertEquals(INICIO, detalle.getFechaPrevista());
        assertTrue(detalle.getRecomendaciones().contains("No requiere preparación previa."));
        assertTrue(detalle.getRecomendaciones().contains("Sin requisitos especiales"));
    }

    @Test
    void aplicaElControlDeAccesoYLasValidaciones() {
        seguimientoService.programar(medico, solicitud.getId(), Periodicidad.SEMANAL, 1, INICIO);
        Long seguimientoId = informacionService.listarMisSeguimientos(usuarioPaciente).get(0)
                .getSeguimientoId();

        assertEquals(1, informacionService.listarPorPaciente(medico, paciente.getId()).size());
        assertEquals(1, informacionService.listarPorPaciente(administrativo, paciente.getId())
                .size());

        Usuario pacienteAjeno = SoporteAceptacion.usuarioConDni("u-pac-2", "00000009Z",
                Rol.PACIENTE);
        pacientes.save(new Paciente(null, "Luis", "Gomez", "00000009Z", null, "600000009",
                "otro@example.invalid", "Calle Ficticia, 9", "HC-DEMO-0009"));

        assertThrows(AccesoDenegado.class,
                () -> informacionService.listarMisSeguimientos(medico));
        assertThrows(AccesoDenegado.class,
                () -> informacionService.listarPorPaciente(pacienteAjeno, paciente.getId()));
        assertThrows(AccesoDenegado.class,
                () -> informacionService.obtenerDetalle(pacienteAjeno, seguimientoId));
        assertThrows(ValidacionIncorrecta.class,
                () -> informacionService.obtenerDetalle(usuarioPaciente, null));
        assertThrows(ValidacionIncorrecta.class,
                () -> informacionService.listarPorPaciente(usuarioPaciente, null));
        assertThrows(EntidadNoEncontrada.class,
                () -> informacionService.obtenerDetalle(usuarioPaciente, 999L));
    }
}
