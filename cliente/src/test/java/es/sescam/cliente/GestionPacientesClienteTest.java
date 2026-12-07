package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.PacienteController;
import es.sescam.cliente.controller.PacienteControllerImpl;
import es.sescam.cliente.model.PacienteDTO;
import es.sescam.cliente.service.api.PacienteApiClient;
import es.sescam.cliente.soporte.PacienteApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.PacienteView;

class GestionPacientesClienteTest {

    private final Solicitante administrativo = new Solicitante("12345678A", RolSolicitante.ADMINISTRADOR);
    private final Solicitante doctor = new Solicitante("12345678B", RolSolicitante.DOCTOR);
    private final Solicitante paciente = new Solicitante("12345678C", RolSolicitante.PACIENTE);

    @Test
    void apiValidaIdentidadRolYConsultas() {
        PacienteApiClient api = new PacienteApiClientDemo("http://localhost");

        assertEquals("http://localhost", api.getBaseUrl());
        assertEquals(401, error(() -> api.obtenerPaciente(null, 1L)));
        assertEquals(400, error(() -> api.obtenerPaciente(doctor, null)));
        assertEquals(403, error(() -> api.obtenerPaciente(paciente, 1L)));
        assertEquals(404, error(() -> api.obtenerPaciente(doctor, 7L)));
        assertEquals(403, error(() -> api.listarPacientes(paciente)));
        assertTrue(api.listarPacientes(doctor).isEmpty());
        assertTrue(api.listarPacientes(administrativo).isEmpty());
    }

    @Test
    void apiAltaCopiaDatosYValidaEntrada() {
        PacienteApiClient api = new PacienteApiClientDemo("http://localhost");
        PacienteDTO original = paciente(5L, "Ana", "Lopez", "123", "HC-1");

        PacienteDTO copia = api.crearPaciente(administrativo, original);

        assertEquals(original.getId(), copia.getId());
        assertEquals(original.getDni(), copia.getDni());
        assertEquals(original.getNumeroHistoriaClinica(), copia.getNumeroHistoriaClinica());
        assertEquals(401, error(() -> api.crearPaciente(null, original)));
        assertEquals(403, error(() -> api.crearPaciente(doctor, original)));
        assertEquals(400, error(() -> api.crearPaciente(administrativo, null)));
        assertEquals(400, error(() -> api.crearPaciente(administrativo, paciente(null, " ", "Lopez", "1", null))));
        assertEquals(400, error(() -> api.crearPaciente(administrativo, paciente(null, "Ana", " ", "1", null))));
        assertEquals(400, error(() -> api.crearPaciente(administrativo, paciente(null, "Ana", "Lopez", null, null))));
    }

    @Test
    void apiActualizarYBajaValidanDatos() {
        PacienteApiClient api = new PacienteApiClientDemo("http://localhost");
        PacienteDTO datos = paciente(null, "Ana", "Lopez", "123", null);

        assertEquals(404, error(() -> api.actualizarPaciente(administrativo, 7L, datos)));
        assertEquals(400, error(() -> api.actualizarPaciente(administrativo, null, datos)));
        assertEquals(400, error(() -> api.actualizarPaciente(administrativo, 1L, null)));
        assertEquals(403, error(() -> api.actualizarPaciente(doctor, 1L, datos)));
        assertEquals(401, error(() -> api.actualizarPaciente(null, 1L, datos)));
        assertEquals(404, error(() -> api.darDeBajaPaciente(administrativo, 7L)));
        assertEquals(400, error(() -> api.darDeBajaPaciente(administrativo, null)));
        assertEquals(403, error(() -> api.darDeBajaPaciente(doctor, 1L)));
        assertEquals(401, error(() -> api.darDeBajaPaciente(null, 1L)));
    }

    @Test
    void apiBuscarPorDniValidaRolYDni() {
        PacienteApiClient api = new PacienteApiClientDemo("http://localhost");

        assertEquals(404, error(() -> api.buscarPacientePorDni(doctor, "123")));
        assertEquals(404, error(() -> api.buscarPacientePorDni(administrativo, "123")));
        assertEquals(403, error(() -> api.buscarPacientePorDni(paciente, "123")));
        assertEquals(400, error(() -> api.buscarPacientePorDni(doctor, null)));
        assertEquals(400, error(() -> api.buscarPacientePorDni(doctor, "  ")));
        assertEquals(401, error(() -> api.buscarPacientePorDni(null, "123")));
    }

    @Test
    void controllerConsultaYListaConExitoYError() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        PacienteController controller = new PacienteControllerImpl(api, vista);

        controller.consultarPaciente(doctor, 1L);
        assertSame(api.paciente, vista.ultimoPaciente);
        controller.listarPacientes(doctor);
        assertEquals(1, vista.ultimosPacientes.size());
        controller.mostrarPaciente(api.paciente);
        controller.mostrarPacientes(List.of(api.paciente));
        controller.mostrarMensaje("ok");
        assertEquals("ok", vista.ultimoMensaje);

        api.error = new ApiException(new ApiError("FORBIDDEN", "Sin permiso", 403));
        controller.consultarPaciente(doctor, 1L);
        assertEquals("Sin permiso", vista.ultimoMensaje);
        controller.listarPacientes(doctor);
        assertEquals("Sin permiso", vista.ultimoMensaje);

        api.error = null;
        api.paciente = null;
        controller.consultarPaciente(doctor, 9L);
        assertTrue(vista.ultimoMensaje.contains("9"));
    }

    @Test
    void controllerAltaModificacionBajaYBusqueda() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        PacienteController controller = new PacienteControllerImpl(api, vista);
        PacienteDTO datos = paciente(null, "Ana", "Lopez", "123", null);

        controller.crearPaciente(administrativo, datos);
        assertEquals("Paciente dado de alta correctamente", vista.ultimaConfirmacion);
        controller.actualizarPaciente(administrativo, 1L, datos);
        assertEquals("Paciente modificado correctamente", vista.ultimaConfirmacion);
        controller.darDeBajaPaciente(administrativo, 1L);
        assertEquals("Paciente dado de baja correctamente", vista.ultimaConfirmacion);
        controller.buscarPorDni(doctor, "123");
        assertSame(api.paciente, vista.ultimoPaciente);

        api.devolverNulo = true;
        vista.ultimoPaciente = null;
        controller.crearPaciente(administrativo, datos);
        assertNull(vista.ultimoPaciente);
        controller.actualizarPaciente(administrativo, 1L, datos);
        assertNull(vista.ultimoPaciente);
        controller.buscarPorDni(doctor, "123");
        assertTrue(vista.ultimoError.contains("DNI"));

        api.devolverNulo = false;
        api.error = new ApiException(new ApiError("BAD", "Datos no válidos", 400));
        controller.crearPaciente(administrativo, datos);
        controller.actualizarPaciente(administrativo, 1L, datos);
        controller.darDeBajaPaciente(administrativo, 1L);
        controller.buscarPorDni(doctor, "123");
        assertEquals("Datos no válidos", vista.ultimoError);
    }

    private int error(org.junit.jupiter.api.function.Executable llamada) {
        return assertThrows(ApiException.class, llamada).getError().getStatus();
    }

    private PacienteDTO paciente(Long id, String nombre, String apellidos, String dni, String historia) {
        return new PacienteDTO(id, nombre, apellidos, dni, LocalDate.of(1990, 1, 1),
                "600", "a@b.com", "Calle 1", historia);
    }

    static class ApiEspia implements PacienteApiClient {
        PacienteDTO paciente = new PacienteDTO(1L, "Ana", "Lopez", "123", null, null, null, null, null);
        ApiException error;
        boolean devolverNulo;

        @Override
        public String getBaseUrl() {
            return "http://local";
        }

        @Override
        public PacienteDTO obtenerPaciente(Solicitante solicitante, Long pacienteId) {
            if (error != null) throw error;
            return devolverNulo ? null : paciente;
        }

        @Override
        public List<PacienteDTO> listarPacientes(Solicitante solicitante) {
            if (error != null) throw error;
            return List.of(paciente);
        }

        @Override
        public PacienteDTO crearPaciente(Solicitante solicitante, PacienteDTO datos) {
            if (error != null) throw error;
            return devolverNulo ? null : paciente;
        }

        @Override
        public PacienteDTO actualizarPaciente(Solicitante solicitante, Long id, PacienteDTO datos) {
            if (error != null) throw error;
            return devolverNulo ? null : paciente;
        }

        @Override
        public void darDeBajaPaciente(Solicitante solicitante, Long id) {
            if (error != null) throw error;
        }

        @Override
        public PacienteDTO buscarPacientePorDni(Solicitante solicitante, String dni) {
            if (error != null) throw error;
            return devolverNulo ? null : paciente;
        }
    }

    static class VistaEspia implements PacienteView {
        PacienteDTO ultimoPaciente;
        List<PacienteDTO> ultimosPacientes = new ArrayList<>();
        String ultimoMensaje;
        String ultimaConfirmacion;
        String ultimoError;

        @Override
        public void mostrarPaciente(PacienteDTO paciente) {
            this.ultimoPaciente = paciente;
        }

        @Override
        public void mostrarPacientes(List<PacienteDTO> pacientes) {
            this.ultimosPacientes = new ArrayList<>(pacientes);
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            this.ultimoMensaje = mensaje;
        }

        @Override
        public void mostrarConfirmacion(String mensaje) {
            this.ultimaConfirmacion = mensaje;
        }

        @Override
        public void mostrarError(String mensaje) {
            this.ultimoError = mensaje;
        }
    }
}
