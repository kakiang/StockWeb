package com.kakiang.StockWeb.exceptions;

public class AssociatedRecordsExistException extends RuntimeException {
    public AssociatedRecordsExistException(String message) {
        super(message);
    }
}
