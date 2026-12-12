package io.github.ivanarroyo28.ojoallink.analysis;

// La convierte en una respuesta 400 con este mensaje la clase error.ApiExceptionHandler.
public class InvalidUrlException extends RuntimeException {

    public static final String MESSAGE = "El enlace no tiene un formato válido";

    public InvalidUrlException() {
        super(MESSAGE);
    }
}
