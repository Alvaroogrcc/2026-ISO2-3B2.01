package es.sescam.servidor.notificaciones;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;

/**
 * Plantillas de texto de las notificaciones enviadas a los pacientes (CU-02).
 * <p>
 * Los textos son genéricos y no incluyen datos clínicos: solo la fecha y hora de
 * la cita, las instrucciones de preparación de la prueba y el aviso de que el
 * informe está disponible.
 * </p>
 */
public final class PlantillasNotificacion {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private PlantillasNotificacion() {
    }

    /**
     * Devuelve el asunto del recordatorio de una cita.
     *
     * @return asunto del recordatorio
     */
    public static String asuntoRecordatorioCita() {
        return "Recordatorio de su cita";
    }

    /**
     * Devuelve el cuerpo del recordatorio de una cita.
     *
     * @param cita cita recordada
     * @return cuerpo del recordatorio
     */
    public static String cuerpoRecordatorioCita(Cita cita) {
        LocalDate fecha = cita == null ? null : cita.getFecha();
        LocalTime hora = cita == null ? null : cita.getHora();
        String fechaTexto = fecha == null ? "la fecha indicada" : "el " + FORMATO_FECHA.format(fecha);
        String horaTexto = hora == null ? "la hora indicada" : "a las " + FORMATO_HORA.format(hora);
        return "Le recordamos que tiene una cita " + fechaTexto + " " + horaTexto
                + ". Acuda con su documentación identificativa.";
    }

    /**
     * Devuelve el asunto de la preparación previa de una prueba.
     *
     * @return asunto de la preparación
     */
    public static String asuntoPreparacionPrueba() {
        return "Preparación previa de su prueba";
    }

    /**
     * Devuelve el cuerpo de la preparación previa de una prueba.
     *
     * @param solicitud solicitud de prueba
     * @return cuerpo de la preparación
     */
    public static String cuerpoPreparacionPrueba(SolicitudPrueba solicitud) {
        String nombre = nombrePrueba(solicitud);
        String preparacion = preparacion(solicitud);
        return "Para la prueba " + nombre + " debe seguir estas instrucciones: " + preparacion;
    }

    /**
     * Devuelve el asunto del aviso de disponibilidad de un informe.
     *
     * @return asunto del aviso
     */
    public static String asuntoInformeDisponible() {
        return "Nuevo informe disponible";
    }

    /**
     * Devuelve el cuerpo del aviso de disponibilidad de un informe.
     *
     * @param informe informe disponible
     * @return cuerpo del aviso
     */
    public static String cuerpoInformeDisponible(InformeClinico informe) {
        String referencia = informe == null || informe.getId() == null
                ? "" : " (referencia " + informe.getId() + ")";
        return "Ya está disponible un nuevo informe clínico asociado a su historia" + referencia
                + ". Puede consultarlo a través de los canales habituales.";
    }

    private static String nombrePrueba(SolicitudPrueba solicitud) {
        if (solicitud == null) {
            return "solicitada";
        }
        TipoPrueba tipo = solicitud.getTipoPrueba();
        if (tipo == null || tipo.getNombre() == null || tipo.getNombre().isBlank()) {
            return "solicitada";
        }
        return tipo.getNombre();
    }

    private static String preparacion(SolicitudPrueba solicitud) {
        if (solicitud == null || solicitud.getPreparacionPrevia() == null
                || solicitud.getPreparacionPrevia().isBlank()) {
            return "siga las indicaciones facilitadas por el centro.";
        }
        return solicitud.getPreparacionPrevia();
    }
}
