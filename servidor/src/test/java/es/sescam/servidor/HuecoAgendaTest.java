package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.HuecoAgenda;

class HuecoAgendaTest {

    @Test
    void constructorVacioYGettersSetters() {
        HuecoAgenda hueco = new HuecoAgenda();
        hueco.setFecha(LocalDate.of(2026, 11, 30));
        hueco.setHoraInicio(LocalTime.of(8, 0));
        hueco.setHoraFin(LocalTime.of(14, 0));
        hueco.setSlotsTotales(24);
        hueco.setSlotsOcupados(2);
        hueco.setSlotsLibres(22);
        hueco.setHorasLibres(List.of(LocalTime.of(8, 30)));
        assertEquals(LocalDate.of(2026, 11, 30), hueco.getFecha());
        assertEquals(LocalTime.of(8, 0), hueco.getHoraInicio());
        assertEquals(LocalTime.of(14, 0), hueco.getHoraFin());
        assertEquals(24, hueco.getSlotsTotales());
        assertEquals(2, hueco.getSlotsOcupados());
        assertEquals(22, hueco.getSlotsLibres());
        assertEquals(1, hueco.getHorasLibres().size());
    }

    @Test
    void constructorCompletoYCopiaDefensiva() {
        List<LocalTime> libres = List.of(LocalTime.of(9, 0), LocalTime.of(9, 30));
        HuecoAgenda hueco = new HuecoAgenda(LocalDate.of(2026, 11, 30),
                LocalTime.of(8, 0), LocalTime.of(10, 0), 4, 2, 2, libres);
        assertEquals(4, hueco.getSlotsTotales());
        assertEquals(2, hueco.getHorasLibres().size());
        hueco.setHorasLibres(null);
        assertTrue(hueco.getHorasLibres().isEmpty());
    }

    @Test
    void constructorConListaNula() {
        HuecoAgenda hueco = new HuecoAgenda(LocalDate.of(2026, 11, 30),
                LocalTime.of(8, 0), LocalTime.of(10, 0), 4, 0, 4, null);
        assertTrue(hueco.getHorasLibres().isEmpty());
    }
}
