package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.SeguimientoController;
import es.sescam.cliente.controller.SeguimientoControllerImpl;
import es.sescam.cliente.model.PeriodicidadDTO;
import es.sescam.cliente.model.ReglaSeguimientoDTO;
import es.sescam.cliente.model.SeguimientoDTO;
import es.sescam.cliente.soporte.SeguimientoApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.view.contratos.SeguimientoView;

/**
 * Pruebas de aceptación del cliente del CU-07.
 */
class SeguimientoClienteTest {

    private static final class VistaFalsa implements SeguimientoView {
        private final List<String> mensajes = new ArrayList<>();
        private List<SeguimientoDTO> seguimientos = List.of();
        private List<ReglaSeguimientoDTO> reglas = List.of();

        @Override
        public void mostrarRegla(ReglaSeguimientoDTO regla) {
            mensajes.add("regla:" + regla.getId());
        }

        @Override
        public void mostrarReglas(List<ReglaSeguimientoDTO> reglas) {
            this.reglas = List.copyOf(reglas);
        }

        @Override
        public void mostrarSeguimiento(SeguimientoDTO seguimiento) {
            mensajes.add("seguimiento:" + seguimiento.getId());
        }

        @Override
        public void mostrarSeguimientos(List<SeguimientoDTO> seguimientos) {
            this.seguimientos = List.copyOf(seguimientos);
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            mensajes.add(mensaje);
        }
    }

    @Test
    void medicoProgramaYPacienteConsultaSeguimientos() {
        VistaFalsa vista = new VistaFalsa();
        SeguimientoController controlador = new SeguimientoControllerImpl(
                new SeguimientoApiClientDemo("http://localhost:8080"), vista);
        Solicitante medico = new Solicitante("00000002B", RolSolicitante.DOCTOR);
        Solicitante paciente = new Solicitante("00000001A", RolSolicitante.PACIENTE);
        LocalDate inicio = LocalDate.of(2026, 12, 14);

        controlador.programar(medico, 1L, PeriodicidadDTO.SEMANAL, 2, inicio);
        controlador.consultarMisSeguimientos(paciente, 1L);
        controlador.consultarReglas(paciente, 1L);

        assertEquals(1, vista.mensajes.size());
        assertTrue(vista.mensajes.get(0).startsWith("regla:"));
        assertEquals(2, vista.seguimientos.size());
        assertEquals(inicio, vista.seguimientos.get(0).getFechaPrevista());
        assertEquals(inicio.plusDays(7), vista.seguimientos.get(1).getFechaPrevista());
        assertEquals(1, vista.reglas.size());
        assertEquals("ACTIVA", vista.reglas.get(0).getEstado());
    }

    @Test
    void cancelacionPermiteReprogramarYRestringeRoles() {
        VistaFalsa vista = new VistaFalsa();
        SeguimientoController controlador = new SeguimientoControllerImpl(
                new SeguimientoApiClientDemo("http://localhost:8080"), vista);
        Solicitante medico = new Solicitante("00000002B", RolSolicitante.DOCTOR);
        Solicitante paciente = new Solicitante("00000001A", RolSolicitante.PACIENTE);

        controlador.programar(medico, 1L, PeriodicidadDTO.MENSUAL, 1, LocalDate.of(2026, 12, 1));
        controlador.cancelar(medico, 1L);
        controlador.reprogramar(medico, 1L, LocalDate.of(2027, 1, 1));
        controlador.consultarMisSeguimientos(paciente, 1L);

        assertEquals("REPROGRAMADO", vista.seguimientos.get(0).getEstado());
        assertEquals(LocalDate.of(2027, 1, 1), vista.seguimientos.get(0).getFechaPrevista());

        int erroresAntes = vista.mensajes.size();
        controlador.programar(paciente, 1L, PeriodicidadDTO.SEMANAL, 1, LocalDate.of(2026, 12, 1));
        controlador.cancelar(paciente, 1L);
        assertEquals(erroresAntes + 2, vista.mensajes.size());
        assertTrue(vista.mensajes.get(erroresAntes).contains("Solo los médicos"));
        assertTrue(vista.mensajes.get(erroresAntes + 1).contains("Solo médicos"));
    }
}
