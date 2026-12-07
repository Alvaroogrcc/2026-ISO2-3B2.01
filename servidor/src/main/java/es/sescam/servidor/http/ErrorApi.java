package es.sescam.servidor.http;

/**
 * Error devuelto por la API HTTP.
 *
 * @param codigo código estable del error
 * @param mensaje mensaje legible para el usuario
 * @param estado código HTTP
 */
public record ErrorApi(String codigo, String mensaje, int estado) {
}
