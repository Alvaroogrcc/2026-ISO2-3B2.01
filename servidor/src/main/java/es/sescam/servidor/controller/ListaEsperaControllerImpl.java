package es.sescam.servidor.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.ListaEsperaService;

/**
 * Implementación del controlador de listas de espera (CU-15).
 * <p>
 * Todas las operaciones se limitan a delegar en {@link ListaEsperaService}.
 * </p>
 */
public class ListaEsperaControllerImpl implements ListaEsperaController {

    private final ListaEsperaService listaEsperaService;

    /**
     * Crea el controlador con el servicio de listas de espera.
     *
     * @param listaEsperaService servicio de listas de espera
     */
    public ListaEsperaControllerImpl(ListaEsperaService listaEsperaService) {
        this.listaEsperaService = Objects.requireNonNull(listaEsperaService, "listaEsperaService");
    }

    @Override
    public ListaEspera agregar(Usuario usuario, Long solicitudId, Long citaId, Prioridad prioridad) {
        return listaEsperaService.agregar(usuario, solicitudId, citaId, prioridad);
    }

    @Override
    public List<ListaEspera> listarPendientes(Usuario usuario, Long tipoPruebaId) {
        return listaEsperaService.listarPendientes(usuario, tipoPruebaId);
    }

    @Override
    public ListaEspera reordenar(Usuario usuario, Long id, Prioridad nuevaPrioridad) {
        return listaEsperaService.reordenar(usuario, id, nuevaPrioridad);
    }

    @Override
    public void retirar(Usuario usuario, Long id) {
        listaEsperaService.retirar(usuario, id);
    }

    @Override
    public Optional<LocalTime> buscarHueco(Usuario usuario, Long doctorId, LocalDate fecha) {
        return listaEsperaService.buscarHueco(usuario, doctorId, fecha);
    }

    @Override
    public ListaEspera asignarSiguiente(Usuario usuario, Long tipoPruebaId, Long doctorId,
                                        LocalDate fecha) {
        return listaEsperaService.asignarSiguiente(usuario, tipoPruebaId, doctorId, fecha);
    }
}
