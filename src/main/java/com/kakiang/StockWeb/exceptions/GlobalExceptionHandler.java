package com.kakiang.StockWeb.exceptions;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleResourceNotFound(ResourceNotFoundException ex) {
        return new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage());
    }

    @ExceptionHandler(DuplicateResourceException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleDuplicateResource(DuplicateResourceException ex) {
        return new ErrorResponse(HttpStatus.CONFLICT.value(), ex.getMessage());
    }

    @ExceptionHandler(AssociatedRecordsExistException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleAssociatedRecordsExistException(AssociatedRecordsExistException ex) {
        return new ErrorResponse(HttpStatus.CONFLICT.value(), ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        String errorMessage = "Une erreur d'intégrité des données s'est produite. Veuillez vérifier vos données";

        if (ex.getMessage() != null && ex.getMessage().contains("duplicate key")) {
            errorMessage = "Un enregistrement avec ce code existe déjà.";
        } else if (ex.getMessage() != null && ex.getMessage().contains("foreign key")) {
            if (ex.getMessage().toLowerCase().contains("delete") ||
                    ex.getMessage().toLowerCase().contains("violates foreign key constraint")) {
                errorMessage = "Impossible de supprimer cet enregistrement car il a des enregistrements associés. Supprimez d'abord les enregistrements associés.";
            } else {
                errorMessage = "Identifiant non valide. L'enregistrement associé n'existe pas.";
            }
        }

        return new ErrorResponse(HttpStatus.CONFLICT.value(), errorMessage);
    }
}
