package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.InformeOperativoDTO;
import es.sescam.cliente.model.TipoInformeOperativo;

class InformeOperativoDTOTest {

    @Test
    void constructorVacioYGettersSetters() {
        InformeOperativoDTO dto = new InformeOperativoDTO();
        dto.setTipo(TipoInformeOperativo.OCUPACION);
        dto.setDesde(LocalDate.of(2026, 11, 30));
        dto.setHasta(LocalDate.of(2026, 12, 1));
        dto.setColumnas(List.of("A", "B"));
        dto.setFilas(List.of(List.of("1", "2")));
        dto.setCsv("A;B\n1;2\n");
        assertEquals(TipoInformeOperativo.OCUPACION, dto.getTipo());
        assertEquals(LocalDate.of(2026, 11, 30), dto.getDesde());
        assertEquals(LocalDate.of(2026, 12, 1), dto.getHasta());
        assertEquals(2, dto.getColumnas().size());
        assertEquals(1, dto.getFilas().size());
        assertEquals("A;B\n1;2\n", dto.getCsv());
        dto.setColumnas(null);
        assertTrue(dto.getColumnas().isEmpty());
        dto.setFilas(null);
        assertTrue(dto.getFilas().isEmpty());
        List<List<String>> conFilaNula = new java.util.ArrayList<>();
        conFilaNula.add(null);
        dto.setFilas(conFilaNula);
        assertTrue(dto.getFilas().get(0).isEmpty());
    }

    @Test
    void constructorCompletoYCopiaDefensiva() {
        List<List<String>> filas = new java.util.ArrayList<>();
        filas.add(new java.util.ArrayList<>(List.of("1")));
        InformeOperativoDTO dto = new InformeOperativoDTO(TipoInformeOperativo.CANCELACIONES,
                LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 1), List.of("A"), filas,
                "csv");
        assertEquals(1, dto.getFilas().size());
        filas.get(0).add("2");
        assertEquals(1, dto.getFilas().get(0).size());
        InformeOperativoDTO vacio = new InformeOperativoDTO(null, null, null, null, null, null);
        assertTrue(vacio.getColumnas().isEmpty());
        assertTrue(vacio.getFilas().isEmpty());
    }
}
