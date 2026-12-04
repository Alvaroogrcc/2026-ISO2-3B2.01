package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.IntegracionHospitalariaController;
import es.sescam.servidor.controller.IntegracionHospitalariaControllerImpl;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.integracion.AntecedenteClinico;
import es.sescam.servidor.integracion.ContextoIntegracion;
import es.sescam.servidor.integracion.EstadoIntegracion;
import es.sescam.servidor.integracion.FalloIntegracion;
import es.sescam.servidor.integracion.MensajeIntegracion;
import es.sescam.servidor.integracion.OperacionAdmision;
import es.sescam.servidor.integracion.ServicioIntegracionHospitalaria;
import es.sescam.servidor.integracion.SistemaHospitalario;
import es.sescam.servidor.model.ImagenMedica;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Pruebas del controlador de integración hospitalaria (CU-20): comprueba que
 * propaga la identidad y delega en el servicio sin lógica de negocio.
 */
class IntegracionHospitalariaControllerImplTest {

    private ServicioFalso servicio;
    private IntegracionHospitalariaController controller;
    private Usuario administrador;

    @BeforeEach
    void setUp() {
        servicio = new ServicioFalso();
        controller = new IntegracionHospitalariaControllerImpl(servicio);
        administrador = new Usuario("u-root", "root", "Root Ficticio",
                EnumSet.of(Rol.ADMINISTRADOR_SISTEMA));
    }

    @Test
    void propagaElTokenYElUsuarioAlConsultarFallos() {
        List<FalloIntegracion> resultado = controller.consultarFallos(administrador, "tok-root");

        assertEquals(List.of(), resultado);
        assertEquals("tok-root", servicio.ultimoContexto.tokenSSO());
        assertEquals(administrador, servicio.ultimoContexto.usuario());
    }

    @Test
    void delegaLaConsultaDeAntecedentesYDeImagenes() {
        List<AntecedenteClinico> antecedentes = controller.obtenerAntecedentes(administrador,
                "tok-root", 1L);
        List<ImagenMedica> imagenes = controller.listarImagenes(administrador, "tok-root",
                new MensajeIntegracion(es.sescam.servidor.integracion.TipoMensajeIntegracion.DICOM,
                        "2024e", ""));

        assertEquals(1, antecedentes.size());
        assertEquals(1, imagenes.size());
        assertEquals(1L, servicio.ultimoPacienteId);
    }

    @Test
    void delegaLosReintentos() {
        FalloIntegracion fallo = new FalloIntegracion(1L, SistemaHospitalario.HCE, "ENVIAR",
                null, "detalle", Instant.EPOCH, "u-root", 1, EstadoIntegracion.PENDIENTE);
        servicio.fallo = fallo;

        assertEquals(fallo, controller.reintentar(administrador, "tok-root", 1L));
        assertEquals(1, controller.reintentarPendientes(administrador, "tok-root"));
        assertEquals(1L, servicio.ultimoFalloId);
    }

    @Test
    void rechazaUsuarioAusente() {
        assertThrows(AccesoDenegado.class,
                () -> controller.consultarFallos(null, "tok-root"));
    }

    private static final class ServicioFalso implements ServicioIntegracionHospitalaria {

        private ContextoIntegracion ultimoContexto;
        private Long ultimoPacienteId;
        private Long ultimoFalloId;
        private FalloIntegracion fallo;

        @Override
        public List<AntecedenteClinico> obtenerAntecedentes(ContextoIntegracion contexto,
                                                            Long pacienteId) {
            ultimoContexto = contexto;
            ultimoPacienteId = pacienteId;
            return List.of(new AntecedenteClinico(1L, 1L, "Antecedente ficticio", Instant.EPOCH));
        }

        @Override
        public void enviarSolicitud(ContextoIntegracion contexto, SolicitudPrueba solicitud) {
            ultimoContexto = contexto;
        }

        @Override
        public void enviarInforme(ContextoIntegracion contexto, InformeClinico informe) {
            ultimoContexto = contexto;
        }

        @Override
        public void sincronizarPaciente(ContextoIntegracion contexto, Paciente paciente,
                                        OperacionAdmision operacion) {
            ultimoContexto = contexto;
        }

        @Override
        public List<ImagenMedica> listarImagenes(ContextoIntegracion contexto,
                                                 MensajeIntegracion mensajeDicom) {
            ultimoContexto = contexto;
            return List.of(new ImagenMedica(1L, "1.2.3", "1", "DICOM", "dicom://pacs/1", "Corte",
                    Instant.EPOCH));
        }

        @Override
        public List<FalloIntegracion> consultarFallos(ContextoIntegracion contexto) {
            ultimoContexto = contexto;
            return List.of();
        }

        @Override
        public FalloIntegracion reintentar(ContextoIntegracion contexto, Long falloId) {
            ultimoContexto = contexto;
            ultimoFalloId = falloId;
            return fallo;
        }

        @Override
        public int reintentarPendientes(ContextoIntegracion contexto) {
            ultimoContexto = contexto;
            return 1;
        }
    }
}
