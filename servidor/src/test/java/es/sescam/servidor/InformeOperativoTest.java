package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.InformeOperativo;
import es.sescam.servidor.model.TipoInformeOperativo;

class InformeOperativoTest {

    @Test
    void constructorVacioYGettersSetters() {
        InformeOperativo informe = new InformeOperativo();
        informe.setTipo(TipoInformeOperativo.OCUPACION);
        informe.setDesde(LocalDate.of(2026, 11, 30));
        informe.setHasta(LocalDate.of(2026, 12, 1));
        informe.setColumnas(List.of("A", "B"));
        informe.setFilas(List.of(List.of("1", "2")));
        assertEquals(TipoInformeOperativo.OCUPACION, informe.getTipo());
        assertEquals(LocalDate.of(2026, 11, 30), informe.getDesde());
        assertEquals(LocalDate.of(2026, 12, 1), informe.getHasta());
        assertEquals(2, informe.getColumnas().size());
        assertEquals(1, informe.getFilas().size());
        informe.setColumnas(null);
        assertTrue(informe.getColumnas().isEmpty());
        informe.setFilas(null);
        assertTrue(informe.getFilas().isEmpty());
    }

    @Test
    void constructorCompletoYCopiaDefensiva() {
        List<List<String>> original = new java.util.ArrayList<>();
        original.add(new java.util.ArrayList<>(List.of("1")));
        InformeOperativo informe = new InformeOperativo(TipoInformeOperativo.CANCELACIONES,
                LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 1), List.of("A"), original);
        assertEquals(TipoInformeOperativo.CANCELACIONES, informe.getTipo());
        assertEquals(1, informe.getFilas().size());
        original.get(0).add("2");
        assertEquals(1, informe.getFilas().get(0).size());
        InformeOperativo conNulos = new InformeOperativo(null, null, null, null, null);
        assertTrue(conNulos.getColumnas().isEmpty());
        assertTrue(conNulos.getFilas().isEmpty());
        List<List<String>> conFilaNula = new java.util.ArrayList<>();
        conFilaNula.add(null);
        InformeOperativo conFilaNulaInforme = new InformeOperativo(
                TipoInformeOperativo.OCUPACION, LocalDate.of(2026, 11, 30),
                LocalDate.of(2026, 12, 1), List.of("A"), conFilaNula);
        assertTrue(conFilaNulaInforme.getFilas().get(0).isEmpty());
    }
}
