package io.github.ivanarroyo28.ojoallink.error;

import io.github.ivanarroyo28.ojoallink.analysis.InvalidUrlException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Convierte los errores en respuestas JSON que el cliente (Angular, Android) puede mostrar.
 *
 * Sin esta clase, Spring Boot responde un 400 genérico y, por seguridad, NO incluye el
 * mensaje de la excepción ({"status":400,"error":"Bad Request",...}). Aquí respondemos
 * con el formato estándar "Problem Details" (RFC 9457), cuyo campo "detail" lleva el texto.
 *
 * @RestControllerAdvice aplica a todos los controladores de la app.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    static final String INVALID_REQUEST = "La solicitud no es válida.";

    // El enlace no se pudo leer (por ejemplo, "esto no es un link").
    @ExceptionHandler(InvalidUrlException.class)
    public ProblemDetail handleInvalidUrl(InvalidUrlException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    // Falló una validación como @NotBlank: usamos el mensaje que pusimos en la anotación.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        String detail = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse(INVALID_REQUEST);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
    }
}
