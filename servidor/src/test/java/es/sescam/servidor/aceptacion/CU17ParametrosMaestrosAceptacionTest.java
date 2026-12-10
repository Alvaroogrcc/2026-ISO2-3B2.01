package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.ParametroPrioridad;
import es.sescam.servidor.model.PoliticaCitacion;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.Protocolo;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.ParametrosMaestrosRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.ParametrosMaestrosServiceImpl;

/**
 * Aceptación CU-17: configuración de parámetros maestros.
 */
class CU17ParametrosMaestrosAceptacionTest {

    private ParametrosMaestrosRepositoryMemoria repositorio;
    private AuditoriaStub auditoria;
    private ParametrosMaestrosServiceImpl servicio;
    private Usuario administrador;
    private Usuario medico;

    @BeforeEach
    void setUp() {
        repositorio = new ParametrosMaestrosRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new ParametrosMaestrosServiceImpl(repositorio, auditoria);
        administrador = SoporteAceptacion.usuario("u-admin-1", Rol.ADMINISTRADOR_SISTEMA);
        medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);
    }

    @Test
    @DisplayName("TC-CU-17-01 - Crear un tipo de prueba y auditar")
    void crearTipoPrueba() {
        TipoPrueba creado = servicio.crearTipoPrueba(administrador, tipoPruebaValido());

        assertNotNull(creado.getId());
        assertEquals("Rx Torax", creado.getNombre());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("CU17_CONFIGURACION")));
    }

    @Test
    @DisplayName("TC-CU-17-02 - Listar tipos de prueba")
    void listarTiposPrueba() {
        servicio.crearTipoPrueba(administrador, tipoPruebaValido());

        List<TipoPrueba> tipos = servicio.listarTiposPrueba(administrador);

        assertEquals(1, tipos.size());
    }

    @Test
    @DisplayName("TC-CU-17-03 - Obtener un tipo existente")
    void obtenerTipoPrueba() {
        TipoPrueba creado = servicio.crearTipoPrueba(administrador, tipoPruebaValido());

        assertTrue(servicio.obtenerTipoPrueba(administrador, creado.getId()).isPresent());
    }

    @Test
    @DisplayName("TC-CU-17-04 - Actualizar un tipo de prueba")
    void actualizarTipoPrueba() {
        TipoPrueba creado = servicio.crearTipoPrueba(administrador, tipoPruebaValido());
        TipoPrueba datos = tipoPruebaValido();
        datos.setNombre("Rx Torax actualizada");

        TipoPrueba editado = servicio.actualizarTipoPrueba(administrador, creado.getId(), datos);

        assertEquals("Rx Torax actualizada", editado.getNombre());
    }

    @Test
    @DisplayName("TC-CU-17-05 - Tipo de prueba nulo")
    void tipoPruebaNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearTipoPrueba(administrador, null));
    }

    @Test
    @DisplayName("TC-CU-17-06 - Nombre de tipo en blanco")
    void nombreTipoBlanco() {
        TipoPrueba tipo = tipoPruebaValido();
        tipo.setNombre(" ");

        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearTipoPrueba(administrador, tipo));
    }

    @Test
    @DisplayName("TC-CU-17-07 - Modalidad nula")
    void modalidadNula() {
        TipoPrueba tipo = tipoPruebaValido();
        tipo.setModalidad(null);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearTipoPrueba(administrador, tipo));
    }

    @Test
    @DisplayName("TC-CU-17-08 - Duración no positiva")
    void duracionNoPositiva() {
        TipoPrueba tipo = tipoPruebaValido();
        tipo.setDuracionEstimadaMinutos(0);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearTipoPrueba(administrador, tipo));
    }

    @Test
    @DisplayName("TC-CU-17-09 - Contraste sin requisitos de seguridad")
    void contrasteSinRequisitos() {
        TipoPrueba tipo = tipoPruebaValido();
        tipo.setUsoContraste(true);
        tipo.setRequisitosSeguridad(" ");

        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearTipoPrueba(administrador, tipo));
    }

    @Test
    @DisplayName("TC-CU-17-10 - Consentimiento sin preparación previa")
    void consentimientoSinPreparacion() {
        TipoPrueba tipo = tipoPruebaValido();
        tipo.setRequiereConsentimientoInformado(true);
        tipo.setPreparacionPrevia(" ");

        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearTipoPrueba(administrador, tipo));
    }

    @Test
    @DisplayName("TC-CU-17-11 - Actualizar un tipo inexistente")
    void actualizarTipoInexistente() {
        assertThrows(NoSuchElementException.class,
                () -> servicio.actualizarTipoPrueba(administrador, 999L, tipoPruebaValido()));
    }

    @Test
    @DisplayName("TC-CU-17-12 - Crear un protocolo y listarlo")
    void crearProtocolo() {
        TipoPrueba tipo = servicio.crearTipoPrueba(administrador, tipoPruebaValido());

        Protocolo creado = servicio.crearProtocolo(administrador, protocoloValido(tipo.getId()));

        assertNotNull(creado.getId());
        assertEquals(1, servicio.listarProtocolos(administrador).size());
    }

    @Test
    @DisplayName("TC-CU-17-13 - Protocolo con tipo inexistente")
    void protocoloTipoInexistente() {
        assertThrows(NoSuchElementException.class,
                () -> servicio.crearProtocolo(administrador, protocoloValido(999L)));
    }

    @Test
    @DisplayName("TC-CU-17-14 - Protocolo sin nombre")
    void protocoloSinNombre() {
        TipoPrueba tipo = servicio.crearTipoPrueba(administrador, tipoPruebaValido());
        Protocolo protocolo = protocoloValido(tipo.getId());
        protocolo.setNombre(" ");

        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearProtocolo(administrador, protocolo));
    }

    @Test
    @DisplayName("TC-CU-17-15 - Protocolo sin estado")
    void protocoloSinEstado() {
        TipoPrueba tipo = servicio.crearTipoPrueba(administrador, tipoPruebaValido());
        Protocolo protocolo = protocoloValido(tipo.getId());
        protocolo.setActivo(null);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearProtocolo(administrador, protocolo));
    }

    @Test
    @DisplayName("TC-CU-17-16 - Crear un horario y listarlo")
    void crearHorario() {
        HorarioAtencion creado = servicio.crearHorario(administrador, horarioValido());

        assertNotNull(creado.getId());
        assertEquals(1, servicio.listarHorarios(administrador).size());
    }

    @Test
    @DisplayName("TC-CU-17-17 - Horario con horas invertidas")
    void horarioInvertido() {
        HorarioAtencion horario = new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(10, 0), LocalTime.of(9, 0), 30, true);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearHorario(administrador, horario));
    }

    @Test
    @DisplayName("TC-CU-17-18 - Horario solapado")
    void horarioSolapado() {
        servicio.crearHorario(administrador, horarioValido());
        HorarioAtencion solapado = new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), 30, true);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearHorario(administrador, solapado));
    }

    @Test
    @DisplayName("TC-CU-17-19 - Actualizar un horario conservando su identificador")
    void actualizarHorarioMismoId() {
        HorarioAtencion creado = servicio.crearHorario(administrador, horarioValido());
        HorarioAtencion datos = new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(10, 0), LocalTime.of(12, 0), 30, true);

        HorarioAtencion editado = servicio.actualizarHorario(administrador, creado.getId(), datos);

        assertEquals(LocalTime.of(10, 0), editado.getHoraInicio());
    }

    @Test
    @DisplayName("TC-CU-17-20 - Crear una política de citación y listarla")
    void crearPolitica() {
        PoliticaCitacion creada = servicio.crearPolitica(administrador, politicaValida());

        assertNotNull(creada.getId());
        assertEquals(1, servicio.listarPoliticas(administrador).size());
    }

    @Test
    @DisplayName("TC-CU-17-21 - Antelación máxima menor que la mínima")
    void antelacionMaximaMenor() {
        PoliticaCitacion politica = politicaValida();
        politica.setDiasAntelacionMinima(5);
        politica.setDiasAntelacionMaxima(3);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearPolitica(administrador, politica));
    }

    @Test
    @DisplayName("TC-CU-17-22 - Máximo de citas por franja no positivo")
    void maximoCitasNoPositivo() {
        PoliticaCitacion politica = politicaValida();
        politica.setMaximoCitasPorFranja(0);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearPolitica(administrador, politica));
    }

    @Test
    @DisplayName("TC-CU-17-23 - Configurar prioridad sin id reutiliza el existente")
    void configurarPrioridadReutiliza() {
        ParametroPrioridad primero = servicio.configurarParametroPrioridad(administrador,
                parametroPrioridad(null, Prioridad.URGENTE));
        ParametroPrioridad segundo = servicio.configurarParametroPrioridad(administrador,
                parametroPrioridad(null, Prioridad.URGENTE));

        assertEquals(primero.getId(), segundo.getId());
        assertEquals(1, servicio.listarParametrosPrioridad(administrador).size());
    }

    @Test
    @DisplayName("TC-CU-17-24 - Parámetro de prioridad con días negativos")
    void parametroDiasNegativos() {
        ParametroPrioridad parametro = parametroPrioridad(null, Prioridad.URGENTE);
        parametro.setDiasMaximosEspera(-1);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.configurarParametroPrioridad(administrador, parametro));
    }

    @Test
    @DisplayName("TC-CU-17-25 - Actualizar un parámetro de prioridad inexistente")
    void parametroInexistente() {
        assertThrows(NoSuchElementException.class,
                () -> servicio.configurarParametroPrioridad(administrador,
                        parametroPrioridad(999L, Prioridad.URGENTE)));
    }

    @Test
    @DisplayName("TC-CU-17-26 - Listar los niveles de prioridad")
    void listarNivelesPrioridad() {
        assertEquals(Prioridad.values().length,
                servicio.listarNivelesPrioridad(administrador).size());
    }

    @Test
    @DisplayName("TC-CU-17-27 - El médico no configura parámetros")
    void medicoNoConfigura() {
        assertThrows(SecurityException.class,
                () -> servicio.crearTipoPrueba(medico, tipoPruebaValido()));
    }

    @Test
    @DisplayName("TC-CU-17-28 - Un usuario nulo es rechazado")
    void usuarioNulo() {
        assertThrows(SecurityException.class, () -> servicio.listarHorarios(null));
    }

    private TipoPrueba tipoPruebaValido() {
        return new TipoPrueba(null, "Rx Torax", Modalidad.RX, "Sala de radiografia", 15,
                "No requiere preparacion", false, false, "No aplica", Prioridad.ORDINARIA, true);
    }

    private Protocolo protocoloValido(Long tipoPruebaId) {
        return new Protocolo(null, tipoPruebaId, "Protocolo", "Descripción", "Paso 1", true);
    }

    private HorarioAtencion horarioValido() {
        return new HorarioAtencion(null, DayOfWeek.MONDAY, LocalTime.of(8, 0),
                LocalTime.of(10, 0), 30, true);
    }

    private PoliticaCitacion politicaValida() {
        return new PoliticaCitacion(null, "Política estándar", "Descripción", 1, 30, 2, true);
    }

    private ParametroPrioridad parametroPrioridad(Long id, Prioridad prioridad) {
        return new ParametroPrioridad(id, prioridad, "Descripción", 7, true);
    }
}
