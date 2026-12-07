package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.InformeOperativoDTO;
import es.sescam.cliente.service.api.InformeOperativoApiClient;
import es.sescam.cliente.soporte.InformeOperativoApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

class InformeOperativoApiClientDemoTest {

    private final InformeOperativoApiClient api =
            new InformeOperativoApiClientDemo("http://localhost");
    private final Solicitante administrador =
            new Solicitante("00000001A", RolSolicitante.ADMINISTRADOR);
    private final LocalDate lunes = LocalDate.of(2026, 11, 30);

    @Test
    void generaLosTresInformesYExporta() {
        InformeOperativoDTO ocupacion = api.generarOcupacion(administrador, lunes, lunes);
        assertEquals(2, ocupacion.getFilas().size());
        assertTrue(ocupacion.getCsv().startsWith("Fecha;Doctor;"));

        InformeOperativoDTO espera = api.generarTiemposEspera(administrador, lunes, lunes);
        assertEquals(2, espera.getFilas().size());

        InformeOperativoDTO cancelaciones = api.generarCancelaciones(administrador, lunes, lunes);
        assertEquals(1, cancelaciones.getFilas().size());

        assertTrue(api.exportar(administrador, ocupacion).contains("Médico Demo"));
        assertEquals("http://localhost", api.getBaseUrl());
    }

    @Test
    void validaRolPeriodoEInforme() {
        Solicitante medico = new Solicitante("00000002B", RolSolicitante.DOCTOR);
        assertThrows(ApiException.class, () -> api.generarOcupacion(medico, lunes, lunes));
        assertThrows(ApiException.class, () -> api.generarOcupacion(null, lunes, lunes));
        assertThrows(ApiException.class, () -> api.generarOcupacion(administrador, null, lunes));
        assertThrows(ApiException.class, () -> api.generarOcupacion(administrador,
                lunes.plusDays(1), lunes));
        assertThrows(ApiException.class, () -> api.exportar(medico,
                new InformeOperativoDTO()));
        assertThrows(ApiException.class, () -> api.exportar(administrador, null));
        Solicitante sinDni = new Solicitante("00000001A", RolSolicitante.ADMINISTRADOR) {
            @Override
            public String getDni() {
                return null;
            }
        };
        Solicitante dniBlanco = new Solicitante("00000001A", RolSolicitante.ADMINISTRADOR) {
            @Override
            public String getDni() {
                return " ";
            }
        };
        assertThrows(ApiException.class, () -> api.generarOcupacion(sinDni, lunes, lunes));
        assertThrows(ApiException.class, () -> api.generarOcupacion(dniBlanco, lunes, lunes));
        assertThrows(ApiException.class, () -> api.exportar(null, new InformeOperativoDTO()));
        assertThrows(ApiException.class, () -> api.exportar(sinDni, new InformeOperativoDTO()));
        assertThrows(ApiException.class, () -> api.exportar(dniBlanco,
                new InformeOperativoDTO()));
        assertThrows(ApiException.class, () -> api.generarOcupacion(administrador, lunes, null));
    }

    @Test
    void exportaSinCsvPrecalculado() {
        InformeOperativoDTO informe = api.generarOcupacion(administrador, lunes, lunes);
        informe.setCsv(null);
        assertTrue(api.exportar(administrador, informe).startsWith("Fecha;Doctor;"));
    }
}
