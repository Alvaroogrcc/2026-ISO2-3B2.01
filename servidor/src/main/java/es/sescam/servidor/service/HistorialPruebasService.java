package es.sescam.servidor.service;

import java.util.List;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EntradaHistorialPrueba;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de negocio del historial de pruebas diagnósticas (CU-03).
 * <p>
 * El paciente consulta las pruebas que ya se han realizado o informado,
 * ordenadas de más reciente a más antigua, y puede abrir el detalle con el
 * informe asociado cuando está disponible. Solo se permite el acceso a las
 * pruebas del propio paciente, identificado por el DNI de su sesión.
 * </p>
 * <p>
 * Todas las operaciones comprueban el rol (RNF-SEG-01) y registran el acceso en
 * la auditoría (RNF-SEG-02). Los mensajes de error no revelan datos clínicos.
 * Las consultas trabajan en memoria y responden por debajo del objetivo p95 de
 * 2 s (RNF-EF-01).
 * </p>
 */
public interface HistorialPruebasService {

    /**
     * Devuelve las pruebas realizadas o informadas del paciente autenticado,
     * ordenadas por fecha de realización descendente y, en su defecto, por fecha
     * de solicitud.
     *
     * @param usuario paciente autenticado; debe tener rol {@code PACIENTE}
     * @return entradas del historial propio; nunca nulo
     * @throws AccesoDenegado si el usuario no es un paciente o no puede
     *         identificarse con un paciente del sistema
     */
    List<EntradaHistorialPrueba> listarMisPruebas(Usuario usuario);

    /**
     * Devuelve el detalle de una prueba del historial propio, incluido el
     * contenido completo del informe cuando existe.
     *
     * @param usuario paciente autenticado; debe tener rol {@code PACIENTE}
     * @param solicitudId identificador de la solicitud de prueba
     * @return entrada del historial con el detalle del informe
     * @throws ValidacionIncorrecta si el identificador es nulo
     * @throws EntidadNoEncontrada si la solicitud no existe o no forma parte del
     *         historial de pruebas realizadas
     * @throws AccesoDenegado si el usuario no es un paciente, no puede
     *         identificarse o la prueba pertenece a otro paciente
     */
    EntradaHistorialPrueba obtenerDetalle(Usuario usuario, Long solicitudId);
}
