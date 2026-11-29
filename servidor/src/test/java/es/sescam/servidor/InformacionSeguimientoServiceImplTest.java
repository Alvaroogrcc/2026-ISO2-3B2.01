package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.catalogo.CatalogoPruebas;
import es.sescam.servidor.catalogo.CatalogoPruebasStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EstadoReglaSeguimiento;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.InformacionSeguimiento;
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
import es.sescam.servidor.service.InformacionSeguimientoService;
import es.sescam.servidor.service.InformacionSeguimientoServiceImpl;

/**
 * Pruebas unitarias del servicio de información de seguimiento (CU-05).
 */
class InformacionSeguimientoServiceImplTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 12, 1);
    private static final String RECOMENDACION_GENERICA =
            "Consulte con su médico para conocer las recomendaciones de esta prueba.";

    private SeguimientoRepositoryMemoria seguimientoRepository;
    private ReglaSeguimientoRepositoryMemoria reglaRepository;
    private PacienteRepositoryMemoria pacienteRepository;
    private ParametrosMaestrosRepositoryMemoria parametrosRepository;
    private CatalogoPruebas catalogo;
    private AuditoriaStub auditoria;
    private InformacionSeguimientoService servicio;

    private Paciente pacienteAna;
    private Paciente pacienteLuis;
    private ReglaSeguimiento reglaAna;
    private Seguimiento seguimientoAna1;
    private Seguimiento seguimientoAna2;
    private Seguimiento seguimientoAna3;
    private Seguimiento seguimientoLuis;

    private Usuario usuarioAna;
    private Usuario usuarioLuis;
    private Usuario medico;
    private Usuario administrativo;
    private Usuario administrador;
    private Usuario sinRol;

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

    @Test
    void elPacienteConsultaSusSeguimientosOrdenadosPorFecha() {
        List<InformacionSeguimiento> seguimientos = servicio.listarMisSeguimientos(usuarioAna);

        assertEquals(3, seguimientos.size());
        assertEquals(List.of(seguimientoAna2.getId(), seguimientoAna1.getId(),
                seguimientoAna3.getId()),
                seguimientos.stream().map(InformacionSeguimiento::getSeguimientoId).toList());

        InformacionSeguimiento primero = seguimientos.get(0);
        assertEquals(pacienteAna.getId(), primero.getPacienteId());
        assertEquals(reglaAna.getId(), primero.getReglaId());
        assertEquals(12L, primero.getCitaId());
        assertEquals(1L, primero.getTipoPruebaId());
        assertEquals("Radiografía de tórax", primero.getTipoPruebaNombre());
        assertEquals(1, primero.getNumeroOrden());
        assertEquals(INICIO, primero.getFechaPrevista());
        assertEquals(EstadoSeguimiento.PENDIENTE, primero.getEstado());
        assertEquals("Descripción del protocolo 1. Paso uno; 2. Paso dos",
                primero.getRecomendaciones());
        assertEquals("No requiere preparación previa.", primero.getPreparacionPrevia());
        assertEquals("Sin requisitos especiales", primero.getRequisitosSeguridad());
    }

    @Test
    void otroPacienteSoloVeSusPropiosDatos() {
        List<InformacionSeguimiento> seguimientos = servicio.listarMisSeguimientos(usuarioLuis);

        assertEquals(1, seguimientos.size());
        assertEquals(seguimientoLuis.getId(), seguimientos.get(0).getSeguimientoId());
        assertEquals(pacienteLuis.getId(), seguimientos.get(0).getPacienteId());

        assertEquals(1, servicio.listarPorPaciente(usuarioLuis, pacienteLuis.getId()).size());
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(usuarioLuis, pacienteAna.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(usuarioLuis, seguimientoAna1.getId()));

        assertEquals(seguimientoLuis.getId(),
                servicio.obtenerDetalle(usuarioLuis, seguimientoLuis.getId()).getSeguimientoId());
    }

    @Test
    void unPacienteSinDniNoPuedeConsultarInformacion() {
        Usuario sinDni = new Usuario("u-sin-dni", "sin.dni", "Sin DNI", (String) null,
                EnumSet.of(Rol.PACIENTE));

        assertThrows(AccesoDenegado.class, () -> servicio.listarMisSeguimientos(sinDni));
        assertThrows(AccesoDenegado.class, () -> servicio.listarRevisionesProgramadas(sinDni));
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(sinDni, seguimientoAna1.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(sinDni, pacienteAna.getId()));
    }

    @Test
    void elPersonalAutorizadoConsultaCualquierPacienteYDetalle() {
        assertEquals(3, servicio.listarPorPaciente(medico, pacienteAna.getId()).size());
        assertEquals(3, servicio.listarPorPaciente(administrativo, pacienteAna.getId()).size());
        assertEquals(3, servicio.listarPorPaciente(administrador, pacienteAna.getId()).size());

        InformacionSeguimiento detalle =
                servicio.obtenerDetalle(medico, seguimientoAna1.getId());
        assertEquals(seguimientoAna1.getId(), detalle.getSeguimientoId());
        assertEquals(EstadoSeguimiento.PENDIENTE, detalle.getEstado());

        assertEquals(0, servicio.listarPorPaciente(medico, 999L).size());
    }

    @Test
    void laConsultaDeDetalleAplicaControlDeAccesoYExistencia() {
        InformacionSeguimiento propio =
                servicio.obtenerDetalle(usuarioAna, seguimientoAna1.getId());
        assertEquals(seguimientoAna1.getId(), propio.getSeguimientoId());

        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerDetalle(usuarioAna, null));
        assertThrows(EntidadNoEncontrada.class, () -> servicio.obtenerDetalle(usuarioAna, 999L));
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(usuarioLuis, seguimientoAna1.getId()));
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerDetalle(null,
                seguimientoAna1.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(sinRol, seguimientoAna1.getId()));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarPorPaciente(medico, null));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(null, pacienteAna.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(sinRol, pacienteAna.getId()));
    }

    @Test
    void lasRevisionesProgramadasExcluyenLosSeguimientosCancelados() {
        seguimientoAna1.setEstado(EstadoSeguimiento.REPROGRAMADO);
        seguimientoRepository.save(seguimientoAna1);

        List<InformacionSeguimiento> revisiones =
                servicio.listarRevisionesProgramadas(usuarioAna);

        assertEquals(2, revisiones.size());
        assertEquals(List.of(seguimientoAna2.getId(), seguimientoAna1.getId()),
                revisiones.stream().map(InformacionSeguimiento::getSeguimientoId).toList());
        assertTrue(revisiones.stream().noneMatch(
                informacion -> informacion.getEstado() == EstadoSeguimiento.CANCELADO));

        assertEquals(1, servicio.listarRevisionesProgramadas(usuarioLuis).size());
        assertThrows(AccesoDenegado.class, () -> servicio.listarRevisionesProgramadas(medico));
        assertThrows(AccesoDenegado.class, () -> servicio.listarRevisionesProgramadas(null));
    }

    @Test
    void usaElProtocoloCuandoExisteParaConstruirLasRecomendaciones() {
        InformacionSeguimiento informacion =
                servicio.obtenerDetalle(usuarioAna, seguimientoAna2.getId());

        assertEquals("Descripción del protocolo 1. Paso uno; 2. Paso dos",
                informacion.getRecomendaciones());
    }

    @Test
    void usaLosDatosDelCatalogoCuandoNoHayProtocolo() {
        Seguimiento seguimiento = guardarConRegla(pacienteAna.getId(), 2L, 2L,
                INICIO.plusDays(90), EstadoSeguimiento.PENDIENTE);

        InformacionSeguimiento informacion =
                servicio.obtenerDetalle(usuarioAna, seguimiento.getId());

        assertEquals("TAC abdominal con contraste", informacion.getTipoPruebaNombre());
        assertEquals("Ayuno de 6 horas y analítica renal reciente. "
                + "Comprobar función renal y alergias al contraste",
                informacion.getRecomendaciones());
        assertEquals("Ayuno de 6 horas y analítica renal reciente.",
                informacion.getPreparacionPrevia());
        assertEquals("Comprobar función renal y alergias al contraste",
                informacion.getRequisitosSeguridad());
    }

    @Test
    void usaUnTextoGenericoCuandoNoHayDatosSuficientes() {
        Seguimiento sinCatalogo = guardarConRegla(pacienteAna.getId(), 99L, 3L,
                INICIO.plusDays(120), EstadoSeguimiento.PENDIENTE);
        InformacionSeguimiento informacionSinCatalogo =
                servicio.obtenerDetalle(usuarioAna, sinCatalogo.getId());
        assertEquals(RECOMENDACION_GENERICA, informacionSinCatalogo.getRecomendaciones());
        assertNull(informacionSinCatalogo.getTipoPruebaNombre());
        assertNull(informacionSinCatalogo.getPreparacionPrevia());
        assertNull(informacionSinCatalogo.getRequisitosSeguridad());

        Seguimiento sinTipo = guardarConRegla(pacienteAna.getId(), null, 3L,
                INICIO.plusDays(150), EstadoSeguimiento.PENDIENTE);
        assertEquals(RECOMENDACION_GENERICA,
                servicio.obtenerDetalle(usuarioAna, sinTipo.getId()).getRecomendaciones());

        Seguimiento sinRegla = guardar(999L, null, pacienteAna.getId(), 1,
                INICIO.plusDays(180), EstadoSeguimiento.PENDIENTE);
        InformacionSeguimiento informacionSinRegla =
                servicio.obtenerDetalle(usuarioAna, sinRegla.getId());
        assertEquals(RECOMENDACION_GENERICA, informacionSinRegla.getRecomendaciones());
        assertNull(informacionSinRegla.getTipoPruebaId());
        assertNull(informacionSinRegla.getTipoPruebaNombre());

        Seguimiento sinReglaId = guardar(null, null, pacienteAna.getId(), 1,
                INICIO.plusDays(240), EstadoSeguimiento.PENDIENTE);
        assertEquals(RECOMENDACION_GENERICA,
                servicio.obtenerDetalle(usuarioAna, sinReglaId.getId()).getRecomendaciones());
    }

    @Test
    void unProtocoloSinTextoUsaElTextoGenerico() {
        parametrosRepository.saveProtocolo(new Protocolo(null, 3L, "Protocolo vacío", null,
                "   ", true));
        Seguimiento seguimiento = guardarConRegla(pacienteAna.getId(), 3L, 3L,
                INICIO.plusDays(210), EstadoSeguimiento.PENDIENTE);

        InformacionSeguimiento informacion =
                servicio.obtenerDetalle(usuarioAna, seguimiento.getId());

        assertEquals(RECOMENDACION_GENERICA, informacion.getRecomendaciones());
        assertEquals("Resonancia magnética lumbar", informacion.getTipoPruebaNombre());
    }

    @Test
    void losDatosSeRefrescanTrasReprogramarUnSeguimiento() {
        LocalDate nuevaFecha = LocalDate.of(2030, 1, 10);
        seguimientoAna2.setFechaPrevista(nuevaFecha);
        seguimientoAna2.setEstado(EstadoSeguimiento.REPROGRAMADO);
        seguimientoRepository.save(seguimientoAna2);

        List<InformacionSeguimiento> seguimientos = servicio.listarMisSeguimientos(usuarioAna);
        InformacionSeguimiento ultimo = seguimientos.get(seguimientos.size() - 1);

        assertEquals(seguimientoAna2.getId(), ultimo.getSeguimientoId());
        assertEquals(nuevaFecha, ultimo.getFechaPrevista());
        assertEquals(EstadoSeguimiento.REPROGRAMADO, ultimo.getEstado());

        InformacionSeguimiento detalle =
                servicio.obtenerDetalle(usuarioAna, seguimientoAna2.getId());
        assertEquals(nuevaFecha, detalle.getFechaPrevista());
        assertEquals(EstadoSeguimiento.REPROGRAMADO, detalle.getEstado());

        assertTrue(servicio.listarRevisionesProgramadas(usuarioAna).stream()
                .anyMatch(informacion -> informacion.getSeguimientoId()
                        .equals(seguimientoAna2.getId())));
    }

    @Test
    void registraEnAuditoriaCadaConsultaSinDatosClinicos() {
        servicio.listarMisSeguimientos(usuarioAna);
        servicio.listarRevisionesProgramadas(usuarioAna);
        servicio.obtenerDetalle(usuarioAna, seguimientoAna2.getId());
        servicio.listarPorPaciente(medico, pacienteAna.getId());

        List<String> eventos = auditoria.getEventos();
        assertTrue(eventos.stream().anyMatch(evento -> evento.contains("|u-ana|SEGUIMIENTO|LECTURA")));
        assertTrue(eventos.stream().anyMatch(
                evento -> evento.contains("|u-ana|SEGUIMIENTO|LECTURA_REVISIONES")));
        assertTrue(eventos.stream().anyMatch(
                evento -> evento.contains("|u-ana|SEGUIMIENTO|LECTURA_DETALLE")));
        assertTrue(eventos.stream().anyMatch(
                evento -> evento.contains("|u-medico|SEGUIMIENTO|LECTURA")));
        assertFalse(eventos.stream().anyMatch(evento -> evento.contains("11111111H")));
        assertFalse(eventos.stream().anyMatch(evento -> evento.contains("Ana")));
    }

    @Test
    void elConstructorRechazaDependenciasNulas() {
        assertThrows(NullPointerException.class, () -> new InformacionSeguimientoServiceImpl(
                null, reglaRepository, pacienteRepository, catalogo, parametrosRepository,
                auditoria));
        assertThrows(NullPointerException.class, () -> new InformacionSeguimientoServiceImpl(
                seguimientoRepository, null, pacienteRepository, catalogo, parametrosRepository,
                auditoria));
        assertThrows(NullPointerException.class, () -> new InformacionSeguimientoServiceImpl(
                seguimientoRepository, reglaRepository, null, catalogo, parametrosRepository,
                auditoria));
        assertThrows(NullPointerException.class, () -> new InformacionSeguimientoServiceImpl(
                seguimientoRepository, reglaRepository, pacienteRepository, null,
                parametrosRepository, auditoria));
        assertThrows(NullPointerException.class, () -> new InformacionSeguimientoServiceImpl(
                seguimientoRepository, reglaRepository, pacienteRepository, catalogo, null,
                auditoria));
        assertThrows(NullPointerException.class, () -> new InformacionSeguimientoServiceImpl(
                seguimientoRepository, reglaRepository, pacienteRepository, catalogo,
                parametrosRepository, null));
    }

    private Seguimiento guardar(Long reglaId, Long citaId, Long pacienteId, int orden,
            LocalDate fecha, EstadoSeguimiento estado) {
        return seguimientoRepository.save(new Seguimiento(null, reglaId, citaId, pacienteId,
                orden, fecha, estado));
    }

    private Seguimiento guardarConRegla(Long pacienteId, Long tipoPruebaId, Long solicitudId,
            LocalDate fecha, EstadoSeguimiento estado) {
        ReglaSeguimiento regla = reglaRepository.save(new ReglaSeguimiento(null, solicitudId,
                pacienteId, 1L, tipoPruebaId, Periodicidad.MENSUAL, 1, fecha,
                EstadoReglaSeguimiento.ACTIVA, "u-medico", Instant.now()));
        return guardar(regla.getId(), null, pacienteId, 1, fecha, estado);
    }
}
