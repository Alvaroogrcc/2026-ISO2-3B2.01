package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.AntecedenteClinicoDTO;
import es.sescam.cliente.model.EstadoIntegracion;
import es.sescam.cliente.model.FalloIntegracionDTO;
import es.sescam.cliente.model.ImagenMedicaDTO;
import es.sescam.cliente.model.SistemaHospitalario;
import es.sescam.cliente.view.IntegracionHospitalariaView;
import es.sescam.cliente.view.IntegracionHospitalariaViewImpl;

/**
 * Pruebas de la vista de integración hospitalaria sin interfaz gráfica (CU-20).
 */
class IntegracionHospitalariaViewImplTest {

    @Test
    void todosLosMetodosDeLaVistaSeEjecutanSinExcepcion() {
        IntegracionHospitalariaView vista = new IntegracionHospitalariaViewImpl();
        AntecedenteClinicoDTO antecedente = new AntecedenteClinicoDTO(1L, 1L,
                "Antecedente ficticio", Instant.now());
        ImagenMedicaDTO imagen = new ImagenMedicaDTO(1L, "1.2.3", "1", "DICOM",
                "pacs://1.2.3/1", "Imagen ficticia", Instant.now());
        FalloIntegracionDTO fallo = new FalloIntegracionDTO(1L, SistemaHospitalario.HCE,
                "enviarSolicitud", null, "Detalle ficticio", Instant.now(), "usuario", 1,
                EstadoIntegracion.PENDIENTE);

        assertDoesNotThrow(() -> vista.mostrarAntecedentes(List.of(antecedente)));
        assertDoesNotThrow(() -> vista.mostrarAntecedentes(List.of()));
        assertDoesNotThrow(() -> vista.mostrarImagenes(List.of(imagen)));
        assertDoesNotThrow(() -> vista.mostrarImagenes(List.of()));
        assertDoesNotThrow(() -> vista.mostrarFallo(fallo));
        assertDoesNotThrow(() -> vista.mostrarFallo(null));
        assertDoesNotThrow(() -> vista.mostrarFallos(List.of(fallo)));
        assertDoesNotThrow(() -> vista.mostrarMensaje("Mensaje"));
        assertDoesNotThrow(() -> vista.mostrarConfirmacion("Confirmación"));
        assertDoesNotThrow(() -> vista.mostrarError("Error"));
    }
}
