package com.kakiang.StockWeb.exceptions;

import org.springframework.dao.DataIntegrityViolationException;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s - Un enregistrement avec %s = %s  existe déjà.", resourceName, fieldName, fieldValue));
    }
}