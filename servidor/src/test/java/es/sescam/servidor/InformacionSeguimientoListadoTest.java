package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.InformacionSeguimiento;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.InformacionSeguimientoServiceImpl;

/**
 * Pruebas de listado, detalle, control de acceso, revisiones programadas,
 * auditoría y constructor del servicio de información de seguimiento (CU-05).
 */
class InformacionSeguimientoListadoTest extends InformacionSeguimientoServiceTestBase {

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
}
