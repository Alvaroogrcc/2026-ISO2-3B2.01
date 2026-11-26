package es.sescam.servidor.repository;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import es.sescam.servidor.model.RegistroAuditoria;

/**
 * Repositorio en memoria de pistas de auditoría (CU-19).
 * <p>
 * Solo permite añadir y consultar. Al añadir o consultar se descartan las pistas
 * cuya fecha sea anterior a {@code ahora - retencion}, de acuerdo con la política
 * de retención inyectada en el arranque. El reloj también se inyecta para poder
 * comprobar la retención sin depender de la hora real.
 * </p>
 */
public class AuditoriaRepositoryMemoria implements AuditoriaRepository {

    private final Duration retencion;
    private final Clock clock;
    private final List<RegistroAuditoria> registros = Collections.synchronizedList(new ArrayList<>());
    private long secuencia;

    /**
     * Crea el repositorio con una política de retención y el reloj del sistema.
     *
     * @param retencion tiempo que se conservan las pistas, mayor que cero
     */
    public AuditoriaRepositoryMemoria(Duration retencion) {
        this(retencion, Clock.systemUTC());
    }

    /**
     * Crea el repositorio con una política de retención y un reloj inyectado.
     *
     * @param retencion tiempo que se conservan las pistas, mayor que cero
     * @param clock reloj usado para aplicar la retención
     */
    public AuditoriaRepositoryMemoria(Duration retencion, Clock clock) {
        this.retencion = Objects.requireNonNull(retencion, "retencion");
        if (retencion.isZero() || retencion.isNegative()) {
            throw new IllegalArgumentException("La retención debe ser mayor que cero");
        }
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public synchronized RegistroAuditoria guardar(RegistroAuditoria registro) {
        Objects.requireNonNull(registro, "registro");
        aplicarRetencion();
        RegistroAuditoria almacenado = new RegistroAuditoria(++secuencia, registro.tipo(),
                registro.usuarioId(), registro.fechaHora(), registro.recurso(),
                registro.accion(), registro.descripcion());
        registros.add(almacenado);
        return almacenado;
    }

    @Override
    public synchronized List<RegistroAuditoria> consultar(String usuarioId, String recurso,
                                                           String accion, Instant desde,
                                                           Instant hasta) {
        aplicarRetencion();
        List<RegistroAuditoria> resultado = new ArrayList<>();
        for (RegistroAuditoria registro : registros) {
            if (cumple(registro, usuarioId, recurso, accion, desde, hasta)) {
                resultado.add(registro);
            }
        }
        return List.copyOf(resultado);
    }

    private void aplicarRetencion() {
        Instant limite = clock.instant().minus(retencion);
        registros.removeIf(registro -> registro.fechaHora().isBefore(limite));
    }

    private boolean cumple(RegistroAuditoria registro, String usuarioId, String recurso,
                           String accion, Instant desde, Instant hasta) {
        return coincide(registro.usuarioId(), usuarioId)
                && coincide(registro.recurso(), recurso)
                && coincide(registro.accion(), accion)
                && (desde == null || !registro.fechaHora().isBefore(desde))
                && (hasta == null || !registro.fechaHora().isAfter(hasta));
    }

    private boolean coincide(String valor, String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return true;
        }
        if (valor == null) {
            return false;
        }
        return valor.toLowerCase(Locale.ROOT).contains(filtro.toLowerCase(Locale.ROOT));
    }
}
