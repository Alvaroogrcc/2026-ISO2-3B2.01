package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.service.ListaEsperaServiceImpl;

/**
 * Pruebas de los métodos de listado, reordenación y retirada de la lista de espera (CU-15).
 */
class ListaEsperaListarYReordenarTest extends ListaEsperaServiceTestBase {

    @Test
    void listarPendientesOrdenaPorPrioridadYAntiguedad() {
        ListaEspera ordinaria = guardarEntrada(Prioridad.ORDINARIA, BASE.plusSeconds(4), 10L);
        ListaEspera urgenteNueva = guardarEntrada(Prioridad.URGENTE, BASE.plusSeconds(2), 10L);
        ListaEspera preferente = guardarEntrada(Prioridad.PREFERENTE, BASE.plusSeconds(3), 10L);
        ListaEspera urgenteAntigua = guardarEntrada(Prioridad.URGENTE, BASE.plusSeconds(1), 10L);
        ListaEspera asignada = guardarEntrada(Prioridad.URGENTE, BASE, 10L);
        asignada.setEstado(EstadoListaEspera.ASIGNADA);
        listaEsperaRepository.save(asignada);
        ListaEspera otroTipo = guardarEntrada(Prioridad.URGENTE, BASE.plusMillis(500), 20L);

        List<ListaEspera> resultado = servicio.listarPendientes(administrativo, null);

        assertEquals(List.of(otroTipo.getId(), urgenteAntigua.getId(), urgenteNueva.getId(),
                preferente.getId(), ordinaria.getId()),
                resultado.stream().map(ListaEspera::getId).toList());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("LECTURA_LISTA_ESPERA")));
    }

    @Test
    void listarPendientesFiltraPorTipoDePrueba() {
        ListaEspera delTipo = guardarEntrada(Prioridad.ORDINARIA, BASE, 10L);
        guardarEntrada(Prioridad.URGENTE, BASE.plusSeconds(1), 20L);

        List<ListaEspera> resultado = servicio.listarPendientes(administrativo, 10L);

        assertEquals(List.of(delTipo.getId()), resultado.stream().map(ListaEspera::getId).toList());
    }

    @Test
    void listarPendientesDescartaCandidatasNulasYNoEnEspera() {
        ListaEspera sinFecha = new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.URGENTE, null, EstadoListaEspera.EN_ESPERA, null, 1L);
        ListaEspera conFecha = new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.URGENTE, BASE, EstadoListaEspera.EN_ESPERA, null, 1L);
        ListaEspera asignada = new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.URGENTE, BASE, EstadoListaEspera.ASIGNADA, null, 1L);
        List<ListaEspera> candidatas = new ArrayList<>();
        candidatas.add(null);
        candidatas.add(asignada);
        candidatas.add(sinFecha);
        candidatas.add(conFecha);
        ListaEsperaServiceImpl servicioConCandidatas = new ListaEsperaServiceImpl(
                new ListaEsperaRepositoryFalso(candidatas), solicitudRepository, citaRepository,
                citaService, parametrosRepository, auditoria);

        List<ListaEspera> resultado = servicioConCandidatas.listarPendientes(administrativo,
                null);

        assertEquals(List.of(conFecha, sinFecha), resultado);
    }

    @Test
    void reordenarCambiaLaPrioridadYAudita() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.ORDINARIA);

        ListaEspera reordenada = servicio.reordenar(administrativo, entrada.getId(),
                Prioridad.PREFERENTE);

        assertEquals(Prioridad.PREFERENTE, reordenada.getPrioridad());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("REORDENACION")));
    }

    @Test
    void reordenarRechazaPrioridadInvalidaEntradaInexistenteYNoEnEspera() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.ORDINARIA);

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reordenar(administrativo, entrada.getId(), Prioridad.BAJA));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.reordenar(administrativo, 999L, Prioridad.URGENTE));

        entrada.setEstado(EstadoListaEspera.RETIRADA);
        listaEsperaRepository.save(entrada);
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reordenar(administrativo, entrada.getId(), Prioridad.URGENTE));
    }

    @Test
    void retirarMarcaLaEntradaYAudita() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.ORDINARIA);

        servicio.retirar(administrativo, entrada.getId());

        assertEquals(EstadoListaEspera.RETIRADA,
                listaEsperaRepository.findById(entrada.getId()).orElseThrow().getEstado());
        assertTrue(auditoria.getEventos().stream().anyMatch(evento -> evento.contains("RETIRADA")));
    }

    @Test
    void retirarRechazaEntradaInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.retirar(administrativo, 999L));
    }

    @Test
    void reordenarYRetirarRechazanIdentificadoresNulos() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reordenar(administrativo, null, Prioridad.URGENTE));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.retirar(administrativo, null));
    }

    @Test
    void reordenarYRetirarRechazanEntradasAsignadas() {
        ListaEspera entrada = listaEsperaRepository.save(new ListaEspera(null, paciente,
                solicitud, tipoPrueba, Prioridad.URGENTE, BASE, EstadoListaEspera.ASIGNADA,
                BASE, 1L));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reordenar(administrativo, entrada.getId(), Prioridad.PREFERENTE));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.retirar(administrativo, entrada.getId()));
        assertEquals(EstadoListaEspera.ASIGNADA,
                listaEsperaRepository.findById(entrada.getId()).orElseThrow().getEstado());
    }
}
