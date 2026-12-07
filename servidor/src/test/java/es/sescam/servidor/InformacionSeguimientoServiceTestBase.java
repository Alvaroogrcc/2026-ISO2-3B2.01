package es.sescam.servidor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;

import org.junit.jupiter.api.BeforeEach;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.catalogo.CatalogoPruebas;
import es.sescam.servidor.catalogo.CatalogoPruebasStub;
import es.sescam.servidor.model.EstadoReglaSeguimiento;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Periodicidad;
import es.sescam.servidor.model.Protocolo;
import es.sescam.servidor.model.ReglaSeguimiento;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.repository.ParametrosMaestrosRepositoryMemoria;
import es.sescam.servidor.repository.ReglaSeguimientoRepositoryMemoria;
import es.sescam.servidor.repository.SeguimientoRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.InformacionSeguimientoServiceImpl;

/**
 * Clase base para las pruebas de {@link InformacionSeguimientoServiceImpl} con el setup
 * común y los helpers de construcción de datos de prueba (CU-05).
 */
abstract class InformacionSeguimientoServiceTestBase {

    static final LocalDate INICIO = LocalDate.of(2026, 12, 1);
    static final String RECOMENDACION_GENERICA =
            "Consulte con su médico para conocer las recomendaciones de esta prueba.";

    SeguimientoRepositoryMemoria seguimientoRepository;
    ReglaSeguimientoRepositoryMemoria reglaRepository;
    PacienteRepositoryMemoria pacienteRepository;
    ParametrosMaestrosRepositoryMemoria parametrosRepository;
    CatalogoPruebas catalogo;
    AuditoriaStub auditoria;
    InformacionSeguimientoServiceImpl servicio;

    Paciente pacienteAna;
    Paciente pacienteLuis;
    ReglaSeguimiento reglaAna;
    Seguimiento seguimientoAna1;
    Seguimiento seguimientoAna2;
    Seguimiento seguimientoAna3;
    Seguimiento seguimientoLuis;

    Usuario usuarioAna;
    Usuario usuarioLuis;
    Usuario medico;
    Usuario administrativo;
    Usuario administrador;
    Usuario sinRol;

    @BeforeEach
    void setUp() {
        seguimientoRepository = new SeguimientoRepositoryMemoria();
        reglaRepository = new ReglaSeguimientoRepositoryMemoria();
        pacienteRepository = new PacienteRepositoryMemoria();
        parametrosRepository = new ParametrosMaestrosRepositoryMemoria();
        catalogo = new CatalogoPruebasStub();
        auditoria = new AuditoriaStub();
        servicio = new InformacionSeguimientoServiceImpl(seguimientoRepository, reglaRepository,
                pacienteRepository, catalogo, parametrosRepository, auditoria);

        pacienteAna = pacienteRepository.save(new Paciente(null, "Ana", "Lopez", "11111111H",
                LocalDate.of(1980, 1, 15), "600000001", "ana@example.invalid",
                "Calle Ficticia, 1", "HC-DEMO-0001"));
        pacienteLuis = pacienteRepository.save(new Paciente(null, "Luis", "Perez", "22222222J",
                LocalDate.of(1975, 5, 20), "600000002", "luis@example.invalid",
                "Calle Ficticia, 2", "HC-DEMO-0002"));

        parametrosRepository.saveProtocolo(new Protocolo(null, 1L, "Protocolo RX",
                "Descripción del protocolo", "1. Paso uno; 2. Paso dos", true));

        reglaAna = reglaRepository.save(new ReglaSeguimiento(null, 1L, pacienteAna.getId(), 1L, 1L,
                Periodicidad.MENSUAL, 3, INICIO, EstadoReglaSeguimiento.ACTIVA, "u-medico",
                Instant.now()));
        seguimientoAna1 = guardar(reglaAna.getId(), 11L, pacienteAna.getId(), 2,
                INICIO.plusDays(30), EstadoSeguimiento.PENDIENTE);
        seguimientoAna2 = guardar(reglaAna.getId(), 12L, pacienteAna.getId(), 1,
                INICIO, EstadoSeguimiento.PENDIENTE);
        seguimientoAna3 = guardar(reglaAna.getId(), 13L, pacienteAna.getId(), 3,
                INICIO.plusDays(60), EstadoSeguimiento.CANCELADO);

        ReglaSeguimiento reglaLuis = reglaRepository.save(new ReglaSeguimiento(null, 2L,
                pacienteLuis.getId(), 1L, 1L, Periodicidad.MENSUAL, 1, INICIO,
                EstadoReglaSeguimiento.ACTIVA, "u-medico", Instant.now()));
        seguimientoLuis = guardar(reglaLuis.getId(), 21L, pacienteLuis.getId(), 1, INICIO,
                EstadoSeguimiento.PENDIENTE);

        usuarioAna = new Usuario("u-ana", "ana.demo", "Ana Demo", "11111111H",
                EnumSet.of(Rol.PACIENTE));
        usuarioLuis = new Usuario("u-luis", "luis.demo", "Luis Demo", "22222222J",
                EnumSet.of(Rol.PACIENTE));
        medico = new Usuario("u-medico", "medico.demo", "Médico Demo",
                EnumSet.of(Rol.MEDICO));
        administrativo = new Usuario("u-admision", "admision.demo", "Admisión Demo",
                EnumSet.of(Rol.ADMINISTRATIVO));
        administrador = new Usuario("u-admin", "admin.demo", "Administrador Demo",
                EnumSet.of(Rol.ADMINISTRADOR_SISTEMA));
        sinRol = new Usuario("u-sin-rol", "sin.rol", "Sin Rol", Collections.emptySet());
    }

    Seguimiento guardar(Long reglaId, Long citaId, Long pacienteId, int orden,
                        LocalDate fecha, EstadoSeguimiento estado) {
        return seguimientoRepository.save(new Seguimiento(null, reglaId, citaId, pacienteId,
                orden, fecha, estado));
    }

    Seguimiento guardarConRegla(Long pacienteId, Long tipoPruebaId, Long solicitudId,
                                LocalDate fecha, EstadoSeguimiento estado) {
        ReglaSeguimiento regla = reglaRepository.save(new ReglaSeguimiento(null, solicitudId,
                pacienteId, 1L, tipoPruebaId, Periodicidad.MENSUAL, 1, fecha,
                EstadoReglaSeguimiento.ACTIVA, "u-medico", Instant.now()));
        return guardar(regla.getId(), null, pacienteId, 1, fecha, estado);
    }
}
