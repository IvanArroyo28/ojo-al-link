package io.github.ivanarroyo28.ojoallink.analysis;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Si esta excepción sale del controlador, Spring responde 400 Bad Request automáticamente.
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidUrlException extends RuntimeException {

    public InvalidUrlException() {
        super("El enlace no tiene un formato válido");
    }
}
