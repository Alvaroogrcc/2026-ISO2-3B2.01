package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.catalogo.CatalogoPruebasStub;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.InformacionSeguimiento;
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Periodicidad;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.Seguimiento;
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
 * Prueba de aceptación del CU-05 con el servicio real del CU-07.
 */
class InformacionSeguimientoAceptacionTest {

    private static final LocalDate INICIO = LocalDate.of(2027, 1, 11);

    private SeguimientoService seguimientoService;
    private InformacionSeguimientoService informacionService;
    private SolicitudPrueba solicitud;
    private Usuario medico;
    private Usuario administrativo;
    private Usuario paciente;

    @BeforeEach
    void setUp() {
        AuditoriaStub auditoria = new AuditoriaStub();
        CitaRepositoryMemoria citaRepository = new CitaRepositoryMemoria();
        ReglaSeguimientoRepositoryMemoria reglaRepository =
                new ReglaSeguimientoRepositoryMemoria();
        SeguimientoRepositoryMemoria seguimientoRepository = new SeguimientoRepositoryMemoria();
        SolicitudPruebaRepositoryMemoria solicitudRepository =
                new SolicitudPruebaRepositoryMemoria();
        PacienteRepositoryMemoria pacienteRepository = new PacienteRepositoryMemoria();
        ParametrosMaestrosRepositoryMemoria parametrosRepository =
                new ParametrosMaestrosRepositoryMemoria();

        seguimientoService = new SeguimientoServiceImpl(reglaRepository, seguimientoRepository,
                solicitudRepository, citaRepository, auditoria);
        informacionService = new InformacionSeguimientoServiceImpl(seguimientoRepository,
                reglaRepository, pacienteRepository, new CatalogoPruebasStub(),
                parametrosRepository, auditoria);

        Paciente pacienteModelo = pacienteRepository.save(new Paciente(null, "Paciente",
                "Anonimo Demo", "00000001A", LocalDate.of(1980, 1, 15), "600000001",
                "paciente.demo@example.invalid", "Calle Ficticia, 1", "HC-DEMO-0001"));
        Doctor doctor = new Doctor(1L, "Medico", "Demo", "00000002B", "COL-DEMO-001",
                "Radiología", "600000002", "medico.demo@example.invalid");
        TipoPrueba tipo = new TipoPrueba(1L, "Radiografía de tórax", Modalidad.RX, "Sala RX-1",
                10, "No requiere preparación previa.", false, false, "Sin requisitos especiales",
                Prioridad.ORDINARIA, true);

        solicitud = new SolicitudPrueba();
        solicitud.setPaciente(pacienteModelo);
        solicitud.setDoctor(doctor);
        solicitud.setTipoPrueba(tipo);
        solicitud = solicitudRepository.save(solicitud);

        medico = new Usuario("u-medico", "medico.demo", "Médico Demo",
                EnumSet.of(Rol.MEDICO));
        administrativo = new Usuario("u-admision", "admision.demo", "Admisión Demo",
                EnumSet.of(Rol.ADMINISTRATIVO));
        paciente = new Usuario("u-paciente", "paciente.demo", "Paciente Demo", "00000001A",
                EnumSet.of(Rol.PACIENTE));
    }

    @Test
    void elFlujoProgramarListarYReprogramarReflejaLaNuevaFecha() {
        seguimientoService.programar(medico, solicitud.getId(), Periodicidad.SEMANAL, 2, INICIO);

        List<InformacionSeguimiento> iniciales =
                informacionService.listarMisSeguimientos(paciente);
        assertEquals(2, iniciales.size());
        assertEquals(INICIO, iniciales.get(0).getFechaPrevista());
        assertEquals(EstadoSeguimiento.PENDIENTE, iniciales.get(0).getEstado());
        assertEquals("Radiografía de tórax", iniciales.get(0).getTipoPruebaNombre());
        assertEquals("No requiere preparación previa. Sin requisitos especiales",
                iniciales.get(0).getRecomendaciones());
        assertEquals(2, informacionService.listarRevisionesProgramadas(paciente).size());

        Long seguimientoId = iniciales.get(1).getSeguimientoId();
        LocalDate nuevaFecha = INICIO.plusDays(45);
        seguimientoService.reprogramar(administrativo, seguimientoId, nuevaFecha);

        List<InformacionSeguimiento> actualizadas =
                informacionService.listarMisSeguimientos(paciente);
        assertEquals(2, actualizadas.size());
        assertEquals(seguimientoId, actualizadas.get(1).getSeguimientoId());
        assertEquals(nuevaFecha, actualizadas.get(1).getFechaPrevista());
        assertEquals(EstadoSeguimiento.REPROGRAMADO, actualizadas.get(1).getEstado());
        assertNotEquals(iniciales.get(1).getFechaPrevista(),
                actualizadas.get(1).getFechaPrevista());

        InformacionSeguimiento detalle =
                informacionService.obtenerDetalle(paciente, seguimientoId);
        assertEquals(nuevaFecha, detalle.getFechaPrevista());
        assertEquals(EstadoSeguimiento.REPROGRAMADO, detalle.getEstado());
        assertEquals(2, informacionService.listarRevisionesProgramadas(paciente).size());

        Long otroId = actualizadas.get(0).getSeguimientoId();
        seguimientoService.cancelar(medico, otroId);
        List<InformacionSeguimiento> trasCancelar =
                informacionService.listarMisSeguimientos(paciente);
        assertEquals(EstadoSeguimiento.CANCELADO,
                trasCancelar.stream()
                        .filter(informacion -> informacion.getSeguimientoId().equals(otroId))
                        .findFirst()
                        .orElseThrow()
                        .getEstado());
        assertEquals(1, informacionService.listarRevisionesProgramadas(paciente).size());
    }
}
