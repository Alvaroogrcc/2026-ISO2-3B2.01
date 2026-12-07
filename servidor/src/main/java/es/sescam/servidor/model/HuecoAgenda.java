package es.sescam.servidor.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Disponibilidad diaria de la agenda de un médico (CU-08).
 * <p>
 * Resume el horario de atención aplicable a una fecha, los slots totales,
 * ocupados y libres, y las horas libres concretas. Es un modelo de lectura sin
 * lógica de negocio.
 * </p>
 */
public class HuecoAgenda {

    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private int slotsTotales;
    private int slotsOcupados;
    private int slotsLibres;
    private List<LocalTime> horasLibres = new ArrayList<>();

    /**
     * Crea una disponibilidad de agenda vacía.
     */
    public HuecoAgenda() {
    }

    /**
     * Crea una disponibilidad de agenda con todos sus datos.
     *
     * @param fecha fecha de la agenda
     * @param horaInicio inicio del horario
     * @param horaFin fin del horario
     * @param slotsTotales número total de slots
     * @param slotsOcupados número de slots ocupados
     * @param slotsLibres número de slots libres
     * @param horasLibres horas libres concretas
     */
    public HuecoAgenda(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
                       int slotsTotales, int slotsOcupados, int slotsLibres,
                       List<LocalTime> horasLibres) {
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.slotsTotales = slotsTotales;
        this.slotsOcupados = slotsOcupados;
        this.slotsLibres = slotsLibres;
        this.horasLibres = horasLibres == null
                ? new ArrayList<>() : new ArrayList<>(horasLibres);
    }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
    public int getSlotsTotales() { return slotsTotales; }
    public void setSlotsTotales(int slotsTotales) { this.slotsTotales = slotsTotales; }
    public int getSlotsOcupados() { return slotsOcupados; }
    public void setSlotsOcupados(int slotsOcupados) { this.slotsOcupados = slotsOcupados; }
    public int getSlotsLibres() { return slotsLibres; }
    public void setSlotsLibres(int slotsLibres) { this.slotsLibres = slotsLibres; }
    public List<LocalTime> getHorasLibres() { return horasLibres; }
    public void setHorasLibres(List<LocalTime> horasLibres) {
        this.horasLibres = horasLibres == null ? new ArrayList<>() : new ArrayList<>(horasLibres);
    }
}
