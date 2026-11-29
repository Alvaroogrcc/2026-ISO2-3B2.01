package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.repository.PacienteRepository;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;

class PacienteRepositoryMemoriaTest {

    @Test
    void saveAsignaIdYNoDuplica() {
        PacienteRepository repo = new PacienteRepositoryMemoria();
        Paciente paciente = paciente(null, "Ana", "123", "HC-1");
        Paciente guardado = repo.save(paciente);
        assertNotNull(guardado.getId());
        guardado.setDireccion("nueva");
        repo.save(guardado);
        assertEquals(1, repo.findAll().size());
        assertTrue(repo.findById(guardado.getId()).isPresent());
    }

    @Test
    void saveConIdActualizaLaSecuenciaYRechazaNulo() {
        PacienteRepository repo = new PacienteRepositoryMemoria();
        Paciente primero = repo.save(paciente(10L, "Ana", "123", "HC-1"));
        Paciente segundo = repo.save(paciente(null, "Luis", "456", "HC-2"));

        assertEquals(10L, primero.getId());
        assertEquals(11L, segundo.getId());
        assertThrows(IllegalArgumentException.class, () -> repo.save(null));
    }

    @Test
    void buscaPorIdDniEHistoriaClinica() {
        PacienteRepository repo = new PacienteRepositoryMemoria();
        Paciente guardado = repo.save(paciente(null, "Ana", "123", "HC-1"));

        assertEquals(guardado.getId(), repo.findById(guardado.getId()).orElseThrow().getId());
        assertEquals(guardado.getId(), repo.findByDni("123").orElseThrow().getId());
        assertEquals(guardado.getId(), repo.findByNumeroHistoriaClinica("HC-1").orElseThrow().getId());
        assertTrue(repo.findById(null).isEmpty());
        assertTrue(repo.findById(99L).isEmpty());
        assertTrue(repo.findByDni(null).isEmpty());
        assertTrue(repo.findByDni(" ").isEmpty());
        assertTrue(repo.findByDni("999").isEmpty());
        assertTrue(repo.findByNumeroHistoriaClinica(null).isEmpty());
        assertTrue(repo.findByNumeroHistoriaClinica(" ").isEmpty());
        assertTrue(repo.findByNumeroHistoriaClinica("HC-9").isEmpty());
    }

    private Paciente paciente(Long id, String nombre, String dni, String historia) {
        return new Paciente(id, nombre, "Lopez", dni, LocalDate.of(1990, 1, 1),
                "600", "a@b.com", "Calle 1", historia);
    }
}
