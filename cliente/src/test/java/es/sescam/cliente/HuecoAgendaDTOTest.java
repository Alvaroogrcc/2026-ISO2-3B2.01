package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.HuecoAgendaDTO;

class HuecoAgendaDTOTest {

    @Test
    void constructorVacioYGettersSetters() {
        HuecoAgendaDTO dto = new HuecoAgendaDTO();
        dto.setFecha(LocalDate.of(2026, 11, 30));
        dto.setHoraInicio(LocalTime.of(8, 0));
        dto.setHoraFin(LocalTime.of(14, 0));
        dto.setSlotsTotales(24);
        dto.setSlotsOcupados(2);
        dto.setSlotsLibres(22);
        dto.setHorasLibres(List.of(LocalTime.of(8, 30)));
        assertEquals(LocalDate.of(2026, 11, 30), dto.getFecha());
        assertEquals(LocalTime.of(8, 0), dto.getHoraInicio());
        assertEquals(LocalTime.of(14, 0), dto.getHoraFin());
        assertEquals(24, dto.getSlotsTotales());
        assertEquals(2, dto.getSlotsOcupados());
        assertEquals(22, dto.getSlotsLibres());
        assertEquals(1, dto.getHorasLibres().size());
    }

    @Test
    void constructorCompletoYCopiaDefensiva() {
        List<LocalTime> libres = List.of(LocalTime.of(9, 0), LocalTime.of(9, 30));
        HuecoAgendaDTO dto = new HuecoAgendaDTO(LocalDate.of(2026, 11, 30),
                LocalTime.of(8, 0), LocalTime.of(10, 0), 4, 2, 2, libres);
        assertEquals(4, dto.getSlotsTotales());
        assertEquals(2, dto.getHorasLibres().size());
        dto.setHorasLibres(null);
        assertTrue(dto.getHorasLibres().isEmpty());
    }

    @Test
    void constructorConListaNula() {
        HuecoAgendaDTO dto = new HuecoAgendaDTO(LocalDate.of(2026, 11, 30),
                LocalTime.of(8, 0), LocalTime.of(10, 0), 4, 0, 4, null);
        assertTrue(dto.getHorasLibres().isEmpty());
    }
}
