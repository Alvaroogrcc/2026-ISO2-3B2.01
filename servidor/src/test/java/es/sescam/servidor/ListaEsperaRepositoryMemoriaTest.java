package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.ListaEsperaRepository;
import es.sescam.servidor.repository.ListaEsperaRepositoryMemoria;

/**
 * Pruebas del repositorio en memoria de listas de espera (CU-15).
 */
class ListaEsperaRepositoryMemoriaTest {

    @Test
    void saveAsignaIdYGuardaLaEntrada() {
        ListaEsperaRepository repositorio = new ListaEsperaRepositoryMemoria();
        ListaEspera guardada = repositorio.save(entrada(null, 10L, 1L, EstadoListaEspera.EN_ESPERA));

        assertNotNull(guardada.getId());
        assertEquals(1, repositorio.findAll().size());
        assertTrue(repositorio.findById(guardada.getId()).isPresent());
    }

    @Test
    void findByIdDevuelveVacioSiNoExisteOEsNulo() {
        ListaEsperaRepository repositorio = new ListaEsperaRepositoryMemoria();
        repositorio.save(entrada(null, 10L, 1L, EstadoListaEspera.EN_ESPERA));

        assertTrue(repositorio.findById(999L).isEmpty());
        assertTrue(repositorio.findById(null).isEmpty());
    }

    @Test
    void findByEstadoFiltraLasEntradas() {
        ListaEsperaRepository repositorio = new ListaEsperaRepositoryMemoria();
        repositorio.save(entrada(null, 10L, 1L, EstadoListaEspera.EN_ESPERA));
        repositorio.save(entrada(null, 10L, 1L, EstadoListaEspera.ASIGNADA));
        repositorio.save(entrada(null, 10L, 1L, EstadoListaEspera.RETIRADA));

        assertEquals(1, repositorio.findByEstado(EstadoListaEspera.EN_ESPERA).size());
        assertEquals(1, repositorio.findByEstado(EstadoListaEspera.ASIGNADA).size());
        assertTrue(repositorio.findByEstado(null).isEmpty());
    }

    @Test
    void findByTipoPruebaIdFiltraLasEntradas() {
        ListaEsperaRepository repositorio = new ListaEsperaRepositoryMemoria();
        repositorio.save(entrada(null, 10L, 1L, EstadoListaEspera.EN_ESPERA));
        repositorio.save(entrada(null, 20L, 1L, EstadoListaEspera.EN_ESPERA));

        assertEquals(1, repositorio.findByTipoPruebaId(10L).size());
        assertTrue(repositorio.findByTipoPruebaId(99L).isEmpty());
        assertTrue(repositorio.findByTipoPruebaId(null).isEmpty());
    }

    @Test
    void findByPacienteIdFiltraLasEntradas() {
        ListaEsperaRepository repositorio = new ListaEsperaRepositoryMemoria();
        repositorio.save(entrada(null, 10L, 1L, EstadoListaEspera.EN_ESPERA));
        repositorio.save(entrada(null, 10L, 2L, EstadoListaEspera.EN_ESPERA));

        assertEquals(1, repositorio.findByPacienteId(1L).size());
        assertTrue(repositorio.findByPacienteId(99L).isEmpty());
        assertTrue(repositorio.findByPacienteId(null).isEmpty());
    }

    @Test
    void lasBusquedasIgnoranEntradasSinPacienteNiTipoDePrueba() {
        ListaEsperaRepository repositorio = new ListaEsperaRepositoryMemoria();
        repositorio.save(new ListaEspera(null, null, null, null, Prioridad.ORDINARIA,
                Instant.now(), EstadoListaEspera.EN_ESPERA, null, 1L));

        assertTrue(repositorio.findByTipoPruebaId(10L).isEmpty());
        assertTrue(repositorio.findByPacienteId(1L).isEmpty());
    }

    @Test
    void saveRechazaEntradaNula() {
        ListaEsperaRepository repositorio = new ListaEsperaRepositoryMemoria();

        assertThrows(IllegalArgumentException.class, () -> repositorio.save(null));
    }

    private ListaEspera entrada(Long id, Long tipoPruebaId, Long pacienteId,
                                EstadoListaEspera estado) {
        Paciente paciente = new Paciente(pacienteId, "Ana", "Lopez", "123", null, "600",
                "a@b", "dir", "HC1");
        Doctor doctor = new Doctor(2L, "Luis", "Perez", "456", "C1", "Radio", "700", "d@b");
        TipoPrueba tipoPrueba = new TipoPrueba(tipoPruebaId, "Prueba", null, "Sala", 15,
                null, false, false, null, Prioridad.ORDINARIA, false);
        SolicitudPrueba solicitud = new SolicitudPrueba(1L, Instant.now(), Prioridad.ORDINARIA,
                "Indicación", "Justificación", null, paciente, doctor, tipoPrueba, false, null,
                false, false, "v1", "medico");
        return new ListaEspera(id, paciente, solicitud, tipoPrueba, Prioridad.ORDINARIA,
                Instant.now(), estado, null, 1L);
    }
}
