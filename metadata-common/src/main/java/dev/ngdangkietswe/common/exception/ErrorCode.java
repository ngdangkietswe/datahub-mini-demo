package dev.ngdangkietswe.common.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    DATASET_NOT_FOUND(HttpStatus.NOT_FOUND, "Dataset not found"),
    DUPLICATE_DATASET(HttpStatus.CONFLICT, "Dataset already exists"),
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Validation failed"),
    KAFKA_ERROR(HttpStatus.SERVICE_UNAVAILABLE, "Kafka error"),
    DB_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Database error");

    private final HttpStatus httpStatus;
    private final String defaultMessage;

    ErrorCode(HttpStatus httpStatus, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}