package com.carnitas.api.shared.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(
            MethodArgumentNotValidException ex) {
        Map<String, String> camposConError = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String campo = ((FieldError) error).getField();
            String mensaje = error.getDefaultMessage();
            camposConError.put(campo, mensaje);
        });

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(construirRespuesta(
                        HttpStatus.BAD_REQUEST,
                        "Validación fallida",
                        "Revisa los campos con error",
                        camposConError));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> manejarArgumentoInvalido(
            IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(construirRespuesta(
                        HttpStatus.BAD_REQUEST,
                        "Solicitud inválida",
                        ex.getMessage(),
                        null));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> manejarCredencialesInvalidas(
            BadCredentialsException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(construirRespuesta(
                        HttpStatus.UNAUTHORIZED,
                        "No autorizado",
                        "Correo o contraseña incorrectos.",
                        null));
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<Map<String, Object>> manejarUsuarioSuspendido(
            DisabledException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(construirRespuesta(
                        HttpStatus.UNAUTHORIZED,
                        "Cuenta suspendida",
                        "Tu cuenta ha sido desactivada. Contacta al administrador.",
                        null));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> manejarAccesoDenegado(
            AccessDeniedException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(construirRespuesta(
                        HttpStatus.FORBIDDEN,
                        "Acceso denegado",
                        "No tienes permisos para realizar esta acción.",
                        null));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> manejarNoEncontrado(
            ResourceNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(construirRespuesta(
                        HttpStatus.NOT_FOUND,
                        "Recurso no encontrado",
                        ex.getMessage(),
                        null));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> manejarEstadoInvalido(
            IllegalStateException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(construirRespuesta(
                        HttpStatus.CONFLICT,
                        "Operación no permitida",
                        ex.getMessage(),
                        null));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarErrorGeneral(Exception ex) {
        log.error("Excepción no controlada en la API", ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(construirRespuesta(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Error interno del servidor",
                        "Ocurrió un error inesperado. Por favor intenta de nuevo.",
                        null));
    }

    private Map<String, Object> construirRespuesta(HttpStatus status, String error,
                                                   String mensaje, Object campos) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("timestamp", LocalDateTime.now().toString());
        respuesta.put("status", status.value());
        respuesta.put("error", error);
        respuesta.put("mensaje", mensaje);
        if (campos != null) {
            respuesta.put("campos", campos);
        }
        return respuesta;
    }
}
