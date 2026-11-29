package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.CanalNotificacion;
import es.sescam.cliente.model.EstadoNotificacion;
import es.sescam.cliente.model.NotificacionDTO;
import es.sescam.cliente.model.TipoNotificacion;

/**
 * Pruebas del DTO de notificaciones del cliente (CU-02).
 */
class NotificacionDTOTest {

    private static final Instant CREACION = Instant.parse("2026-11-28T08:00:00Z");
    private static final Instant ENVIO = Instant.parse("2026-11-28T08:01:00Z");

    @Test
    void elConstructorVacioCreaUnaNotificacionSinDatos() {
        NotificacionDTO dto = new NotificacionDTO();

        assertNull(dto.getId());
        assertNull(dto.getPacienteId());
        assertNull(dto.getTipo());
        assertNull(dto.getCanal());
        assertNull(dto.getDestinatario());
        assertNull(dto.getAsunto());
        assertNull(dto.getMensaje());
        assertNull(dto.getFechaCreacion());
        assertNull(dto.getFechaEnvio());
        assertNull(dto.getEstado());
        assertEquals(0, dto.getIntentos());
        assertNull(dto.getReferenciaId());
        assertNull(dto.getError());
    }

    @Test
    void losAccesoresGuardanYDevuelvenTodosLosDatos() {
        NotificacionDTO dto = new NotificacionDTO();
        dto.setId(1L);
        dto.setPacienteId(10L);
        dto.setTipo(TipoNotificacion.PREPARACION_PRUEBA);
        dto.setCanal(CanalNotificacion.SMS);
        dto.setDestinatario("600000001");
        dto.setAsunto("Preparación");
        dto.setMensaje("Mensaje");
        dto.setFechaCreacion(CREACION);
        dto.setFechaEnvio(ENVIO);
        dto.setEstado(EstadoNotificacion.ENVIADA);
        dto.setIntentos(2);
        dto.setReferenciaId(20L);
        dto.setError("ninguno");

        assertEquals(1L, dto.getId());
        assertEquals(10L, dto.getPacienteId());
        assertEquals(TipoNotificacion.PREPARACION_PRUEBA, dto.getTipo());
        assertEquals(CanalNotificacion.SMS, dto.getCanal());
        assertEquals("600000001", dto.getDestinatario());
        assertEquals("Preparación", dto.getAsunto());
        assertEquals("Mensaje", dto.getMensaje());
        assertEquals(CREACION, dto.getFechaCreacion());
        assertEquals(ENVIO, dto.getFechaEnvio());
        assertEquals(EstadoNotificacion.ENVIADA, dto.getEstado());
        assertEquals(2, dto.getIntentos());
        assertEquals(20L, dto.getReferenciaId());
        assertEquals("ninguno", dto.getError());
    }

    @Test
    void elConstructorConDatosAsignaTodosLosCampos() {
        NotificacionDTO dto = new NotificacionDTO(1L, 10L, TipoNotificacion.INFORME_DISPONIBLE,
                CanalNotificacion.PUSH, "paciente-10", "Informe", "Mensaje", CREACION, ENVIO,
                EstadoNotificacion.FALLIDA, 3, 30L, "Error de entrega");

        assertEquals(1L, dto.getId());
        assertEquals(10L, dto.getPacienteId());
        assertEquals(TipoNotificacion.INFORME_DISPONIBLE, dto.getTipo());
        assertEquals(CanalNotificacion.PUSH, dto.getCanal());
        assertEquals("paciente-10", dto.getDestinatario());
        assertEquals("Informe", dto.getAsunto());
        assertEquals("Mensaje", dto.getMensaje());
        assertEquals(CREACION, dto.getFechaCreacion());
        assertEquals(ENVIO, dto.getFechaEnvio());
        assertEquals(EstadoNotificacion.FALLIDA, dto.getEstado());
        assertEquals(3, dto.getIntentos());
        assertEquals(30L, dto.getReferenciaId());
        assertEquals("Error de entrega", dto.getError());
    }
}
