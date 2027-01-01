package com.altheasystems.backend.shared.api;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

@RestControllerAdvice
public class ApiErrorHandler extends ResponseEntityExceptionHandler {
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request
    ) {
        HttpStatus knownStatus = HttpStatus.resolve(status.value());
        String code = knownStatus == null ? "HTTP_" + status.value() : knownStatus.name();
        String message = switch (status.value()) {
            case 400 -> "La requête est invalide.";
            case 401 -> "Authentification requise.";
            case 403 -> "Accès refusé.";
            case 404 -> "Ressource introuvable.";
            case 405 -> "Méthode HTTP non autorisée.";
            case 406 -> "Format de réponse non pris en charge.";
            case 415 -> "Format de requête non pris en charge.";
            default -> status.is5xxServerError()
                    ? "Une erreur interne est survenue."
                    : "La requête n’a pas pu être traitée.";
        };

        if (exception instanceof ApiException apiException && !status.is5xxServerError()) {
            code = apiException.getCode();
            message = apiException.getReason();
        } else if (exception instanceof HttpMessageNotReadableException) {
            code = "INVALID_REQUEST_BODY";
            message = "Le corps de la requête est absent ou invalide.";
        } else if (exception instanceof MethodArgumentNotValidException) {
            code = "VALIDATION_FAILED";
            message = "Certains champs sont invalides.";
        }

        Object data = null;
        if (exception instanceof MethodArgumentNotValidException validation) {
            data = new ValidationErrors(validation.getBindingResult().getFieldErrors().stream()
                    .map(error -> new FieldValidationError(error.getField(), error.getDefaultMessage()))
                    .toList());
        }

        return super.handleExceptionInternal(exception, new ApiResponse<>(code, message, null, data),
                headers, status, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpectedError(Exception exception, WebRequest request) {
        logger.error("Unexpected API error", exception);
        return handleExceptionInternal(exception, null, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    private record FieldValidationError(String field, String message) {
    }

    private record ValidationErrors(List<FieldValidationError> errors) {
    }
}
