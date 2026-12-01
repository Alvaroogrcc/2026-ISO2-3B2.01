package es.sescam.servidor.controller;

import java.util.List;
import java.util.Objects;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.integracion.AntecedenteClinico;
import es.sescam.servidor.integracion.ContextoIntegracion;
import es.sescam.servidor.integracion.FalloIntegracion;
import es.sescam.servidor.integracion.MensajeIntegracion;
import es.sescam.servidor.integracion.OperacionAdmision;
import es.sescam.servidor.integracion.ServicioIntegracionHospitalaria;
import es.sescam.servidor.model.ImagenMedica;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de la puerta de entrada de la integración hospitalaria (CU-20).
 */
public class IntegracionHospitalariaControllerImpl implements IntegracionHospitalariaController {

    private final ServicioIntegracionHospitalaria servicio;

    /**
     * Crea el controlador con el servicio de integración.
     *
     * @param servicio servicio de integración hospitalaria
     */
    public IntegracionHospitalariaControllerImpl(ServicioIntegracionHospitalaria servicio) {
        this.servicio = Objects.requireNonNull(servicio, "servicio");
    }

    @Override
    public List<FalloIntegracion> consultarFallos(Usuario usuario, String tokenSSO) {
        return servicio.consultarFallos(contexto(usuario, tokenSSO));
    }

    @Override
    public FalloIntegracion reintentar(Usuario usuario, String tokenSSO, Long falloId) {
        return servicio.reintentar(contexto(usuario, tokenSSO), falloId);
    }

    @Override
    public int reintentarPendientes(Usuario usuario, String tokenSSO) {
        return servicio.reintentarPendientes(contexto(usuario, tokenSSO));
    }

    @Override
    public List<AntecedenteClinico> obtenerAntecedentes(Usuario usuario, String tokenSSO,
                                                        Long pacienteId) {
        return servicio.obtenerAntecedentes(contexto(usuario, tokenSSO), pacienteId);
    }

    @Override
    public List<ImagenMedica> listarImagenes(Usuario usuario, String tokenSSO,
                                             MensajeIntegracion mensajeDicom) {
        return servicio.listarImagenes(contexto(usuario, tokenSSO), mensajeDicom);
    }

    @Override
    public void enviarSolicitud(Usuario usuario, String tokenSSO, SolicitudPrueba solicitud) {
        servicio.enviarSolicitud(contexto(usuario, tokenSSO), solicitud);
    }

    @Override
    public void enviarInforme(Usuario usuario, String tokenSSO, InformeClinico informe) {
        servicio.enviarInforme(contexto(usuario, tokenSSO), informe);
    }

    @Override
    public void sincronizarPaciente(Usuario usuario, String tokenSSO, Paciente paciente,
                                    OperacionAdmision operacion) {
        servicio.sincronizarPaciente(contexto(usuario, tokenSSO), paciente, operacion);
    }

    private ContextoIntegracion contexto(Usuario usuario, String tokenSSO) {
        if (usuario == null) {
            throw new AccesoDenegado("El usuario es obligatorio para la integración");
        }
        return new ContextoIntegracion(tokenSSO, usuario);
    }
}
