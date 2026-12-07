package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.integracion.stubs.notificaciones.PlantillasNotificacion;

/**
 * Pruebas de las plantillas de texto de las notificaciones (CU-02).
 */
class PlantillasNotificacionTest {

    @Test
    void elRecordatorioIncluyeFechaYHoraCuandoEstanDisponibles() {
        Cita cita = new Cita();
        cita.setFecha(LocalDate.of(2026, 12, 1));
        cita.setHora(LocalTime.of(9, 30));

        String cuerpo = PlantillasNotificacion.cuerpoRecordatorioCita(cita);

        assertTrue(cuerpo.contains("01/12/2026"));
        assertTrue(cuerpo.contains("09:30"));
        assertTrue(PlantillasNotificacion.asuntoRecordatorioCita().contains("Recordatorio"));
    }

    @Test
    void elRecordatorioAdmiteCitasSinFechaNiHoraONulas() {
        Cita cita = new Cita();

        String sinDatos = PlantillasNotificacion.cuerpoRecordatorioCita(cita);
        String nula = PlantillasNotificacion.cuerpoRecordatorioCita(null);

        assertTrue(sinDatos.contains("la fecha indicada"));
        assertTrue(sinDatos.contains("la hora indicada"));
        assertTrue(nula.contains("la fecha indicada"));
    }

    @Test
    void laPreparacionIncluyeElNombreYLasInstrucciones() {
        TipoPrueba tipo = new TipoPrueba();
        tipo.setNombre("TAC abdominal");
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setTipoPrueba(tipo);
        solicitud.setPreparacionPrevia("Ayuno de 6 horas");

        String cuerpo = PlantillasNotificacion.cuerpoPreparacionPrueba(solicitud);

        assertTrue(cuerpo.contains("TAC abdominal"));
        assertTrue(cuerpo.contains("Ayuno de 6 horas"));
        assertTrue(PlantillasNotificacion.asuntoPreparacionPrueba().contains("Preparación"));
    }

    @Test
    void laPreparacionAdmiteDatosAusentes() {
        TipoPrueba sinNombre = new TipoPrueba();
        TipoPrueba nombreEnBlanco = new TipoPrueba();
        nombreEnBlanco.setNombre("   ");
        SolicitudPrueba sinTipo = new SolicitudPrueba();
        SolicitudPrueba preparacionEnBlanco = new SolicitudPrueba();
        preparacionEnBlanco.setPreparacionPrevia("   ");

        String conTipoSinNombre = PlantillasNotificacion.cuerpoPreparacionPrueba(
                solicitud(sinNombre, "Instrucciones"));
        String conNombreEnBlanco = PlantillasNotificacion.cuerpoPreparacionPrueba(
                solicitud(nombreEnBlanco, "Instrucciones"));
        String sinTipoNiPreparacion = PlantillasNotificacion.cuerpoPreparacionPrueba(sinTipo);
        String conPreparacionEnBlanco = PlantillasNotificacion.cuerpoPreparacionPrueba(
                preparacionEnBlanco);
        String nula = PlantillasNotificacion.cuerpoPreparacionPrueba(null);

        assertTrue(conTipoSinNombre.contains("solicitada"));
        assertTrue(conNombreEnBlanco.contains("solicitada"));
        assertTrue(sinTipoNiPreparacion.contains("solicitada"));
        assertTrue(sinTipoNiPreparacion.contains("siga las indicaciones"));
        assertTrue(conPreparacionEnBlanco.contains("siga las indicaciones"));
        assertTrue(nula.contains("solicitada"));
    }

    @Test
    void elAvisoDeInformeIncluyeLaReferenciaCuandoExiste() {
        InformeClinico informe = new InformeClinico();
        informe.setId(7L);

        String conReferencia = PlantillasNotificacion.cuerpoInformeDisponible(informe);
        String sinReferencia = PlantillasNotificacion.cuerpoInformeDisponible(new InformeClinico());
        String nulo = PlantillasNotificacion.cuerpoInformeDisponible(null);

        assertTrue(conReferencia.contains("referencia 7"));
        assertTrue(sinReferencia.contains("disponible"));
        assertTrue(nulo.contains("disponible"));
        assertTrue(PlantillasNotificacion.asuntoInformeDisponible().contains("informe"));
    }

    private SolicitudPrueba solicitud(TipoPrueba tipo, String preparacion) {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setTipoPrueba(tipo);
        solicitud.setPreparacionPrevia(preparacion);
        solicitud.setPaciente(new Paciente());
        return solicitud;
    }
}
