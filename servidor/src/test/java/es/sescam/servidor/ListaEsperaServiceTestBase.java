package es.sescam.servidor;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;

import org.junit.jupiter.api.BeforeEach;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.ListaEsperaRepositoryMemoria;
import es.sescam.servidor.repository.ParametrosMaestrosRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.ListaEsperaServiceImpl;

/**
 * Clase base para las pruebas de {@link ListaEsperaServiceImpl} con el setup
 * común y los helpers de construcción de datos de prueba (CU-15).
 */
abstract class ListaEsperaServiceTestBase {

    static final LocalDate LUNES = LocalDate.of(2026, 11, 30);
    static final Instant BASE = Instant.parse("2026-11-20T00:00:00Z");

    ListaEsperaRepositoryMemoria listaEsperaRepository;
    SolicitudPruebaRepositoryMemoria solicitudRepository;
    CitaRepositoryMemoria citaRepository;
    ParametrosMaestrosRepositoryMemoria parametrosRepository;
    AuditoriaStub auditoria;
    CitaServiceEspia citaService;
    ListaEsperaServiceImpl servicio;

    Paciente paciente;
    Paciente otroPaciente;
    Doctor doctor;
    TipoPrueba tipoPrueba;
    SolicitudPrueba solicitud;
    Cita citaPendiente;
    Usuario administrativo;
    Usuario medico;

    @BeforeEach
    void setUp() {
        listaEsperaRepository = new ListaEsperaRepositoryMemoria();
        solicitudRepository = new SolicitudPruebaRepositoryMemoria();
        citaRepository = new CitaRepositoryMemoria();
        parametrosRepository = new ParametrosMaestrosRepositoryMemoria();
        auditoria = new AuditoriaStub();
        citaService = new CitaServiceEspia();

        paciente = new Paciente(1L, "Ana", "Lopez", "123", null, "600", "a@b", "dir", "HC1");
        otroPaciente = new Paciente(2L, "Luis", "Gomez", "456", null, "601", "l@b", "dir", "HC2");
        doctor = new Doctor(2L, "Marta", "Ruiz", "789", "C1", "Radio", "700", "m@b");
        tipoPrueba = new TipoPrueba(10L, "Radiografía", null, "Sala", 15, null, false, false,
                null, Prioridad.ORDINARIA, false);
        solicitud = solicitudRepository.save(nuevaSolicitud(paciente, Prioridad.ORDINARIA,
                tipoPrueba, 100L));
        citaPendiente = citaRepository.save(nuevaCita("PENDIENTE", paciente));

        administrativo = new Usuario("adm-1", "adm", "Adm", EnumSet.of(Rol.ADMINISTRATIVO));
        medico = new Usuario("med-1", "med", "Med", EnumSet.of(Rol.MEDICO));
        servicio = new ListaEsperaServiceImpl(listaEsperaRepository, solicitudRepository,
                citaRepository, citaService, parametrosRepository, auditoria);
    }

    void guardarHorario() {
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), 30, true));
    }

    ListaEspera guardarEntrada(Prioridad prioridad, Instant fechaEntrada,
                               Long tipoPruebaId) {
        TipoPrueba tipo = new TipoPrueba(tipoPruebaId, "Prueba " + tipoPruebaId, null, "Sala",
                15, null, false, false, null, prioridad, false);
        SolicitudPrueba solicitudEntrada = nuevaSolicitud(paciente, prioridad, tipo,
                100L + listaEsperaRepository.findAll().size());
        return listaEsperaRepository.save(new ListaEspera(null, paciente, solicitudEntrada, tipo,
                prioridad, fechaEntrada, EstadoListaEspera.EN_ESPERA, null, 1L));
    }

    SolicitudPrueba nuevaSolicitud(Paciente pacienteSolicitud, Prioridad prioridad,
                                   TipoPrueba tipo, Long id) {
        return new SolicitudPrueba(id, BASE, prioridad, "Indicación", "Justificación", null,
                pacienteSolicitud, doctor, tipo, false, null, false, false, "v1", "medico");
    }

    Cita nuevaCita(String estado, Paciente pacienteCita) {
        return new Cita(null, null, null, estado, pacienteCita, doctor);
    }
}
