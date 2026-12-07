package es.sescam.servidor.http;

import java.util.concurrent.CountDownLatch;

import es.sescam.servidor.config.ConfiguracionServidor;

/**
 * Arranque del servidor HTTP.
 * <p>
 * Uso: {@code java -jar servidor.jar [--port=8080]} o la variable de entorno
 * {@code PORT}.
 * </p>
 */
public final class ServidorHttpMain {

    private ServidorHttpMain() {
    }

    /**
     * Arranca el servidor y espera hasta que se detiene el proceso.
     *
     * @param args argumentos de línea de comandos
     * @throws Exception si no se puede arrancar
     */
    public static void main(String[] args) throws Exception {
        int puerto = puerto(args);
        ConfiguracionServidor configuracion = new ConfiguracionServidor();
        ServidorHttp servidor = new ServidorHttp(configuracion, puerto);
        CountDownLatch parada = new CountDownLatch(1);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            servidor.close();
            parada.countDown();
        }));
        servidor.start();
        System.out.println("SESCAM - Servidor HTTP de radiodiagnóstico");
        System.out.println("API: " + servidor.getUrlBase() + "/api/v1/{recurso}/{operacion}");
        System.out.println("Salud: " + servidor.getUrlBase() + "/health");
        System.out.println("Tokens de demostración: " + ConfiguracionServidor.TOKEN_ADMIN
                + ", " + ConfiguracionServidor.TOKEN_MEDICO + ", "
                + ConfiguracionServidor.TOKEN_ADMINISTRATIVO + ", "
                + ConfiguracionServidor.TOKEN_PACIENTE);
        parada.await();
    }

    private static int puerto(String[] args) {
        String valor = null;
        for (String argumento : args) {
            if (argumento.startsWith("--port=")) {
                valor = argumento.substring("--port=".length());
            } else if (!argumento.startsWith("-")) {
                valor = argumento;
            }
        }
        if (valor == null) {
            valor = System.getenv("PORT");
        }
        return valor == null || valor.isBlank() ? 8080 : Integer.parseInt(valor);
    }
}
