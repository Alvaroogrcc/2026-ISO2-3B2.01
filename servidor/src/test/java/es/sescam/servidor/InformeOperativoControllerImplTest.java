package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.InformeOperativoController;
import es.sescam.servidor.controller.InformeOperativoControllerImpl;
import es.sescam.servidor.model.InformeOperativo;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.InformeOperativoService;

class InformeOperativoControllerImplTest {

    @Test
    void delegaEnElServicio() {
        InformeOperativo informe = new InformeOperativo();
        ServicioEspia servicio = new ServicioEspia(informe);
        InformeOperativoController controlador =
                new InformeOperativoControllerImpl(servicio);
        Usuario usuario = new Usuario("u1", "adm", "Admisión",
                java.util.EnumSet.of(Rol.ADMINISTRATIVO));
        LocalDate desde = LocalDate.of(2026, 11, 30);
        LocalDate hasta = LocalDate.of(2026, 12, 1);

        assertSame(informe, controlador.generarOcupacion(usuario, desde, hasta));
        assertSame(informe, controlador.generarTiemposEspera(usuario, desde, hasta));
        assertSame(informe, controlador.generarCancelaciones(usuario, desde, hasta));
        assertEquals("csv", controlador.exportar(usuario, informe));
        assertEquals(3, servicio.generaciones);
    }

    @Test
    void exigeServicioNoNulo() {
        assertThrows(NullPointerException.class,
                () -> new InformeOperativoControllerImpl(null));
    }

    private static final class ServicioEspia implements InformeOperativoService {

        private final InformeOperativo informe;
        private int generaciones;

        private ServicioEspia(InformeOperativo informe) {
            this.informe = informe;
        }

        @Override
        public InformeOperativo generarOcupacion(Usuario usuario, LocalDate desde,
                                                 LocalDate hasta) {
            generaciones++;
            return informe;
        }

        @Override
        public InformeOperativo generarTiemposEspera(Usuario usuario, LocalDate desde,
                                                     LocalDate hasta) {
            generaciones++;
            return informe;
        }

        @Override
        public InformeOperativo generarCancelaciones(Usuario usuario, LocalDate desde,
                                                     LocalDate hasta) {
            generaciones++;
            return informe;
        }

        @Override
        public String exportar(Usuario usuario, InformeOperativo informe) {
            return "csv";
        }
    }
}
