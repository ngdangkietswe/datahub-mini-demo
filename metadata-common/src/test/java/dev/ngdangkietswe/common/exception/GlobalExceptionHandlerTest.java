package dev.ngdangkietswe.common.exception;

import dev.ngdangkietswe.common.response.ApiResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Collections;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @Mock
    private MethodArgumentNotValidException validException;
    @Mock
    private BindingResult bindingResult;
    @Mock
    private FieldError fieldError;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleApiException_returnsCorrectResponse() {
        ApiException ex = new ApiException(ErrorCode.DATASET_NOT_FOUND, "Dataset not found: test");

        ResponseEntity<ApiResponse<Void>> response = handler.handleApiException(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo("error");
        assertThat(response.getBody().getError().getCode()).isEqualTo("DATASET_NOT_FOUND");
        assertThat(response.getBody().getError().getMessage()).isEqualTo("Dataset not found: test");
        assertThat(response.getBody().getError().getTimestamp()).isNotNull();
    }

    @Test
    void handleValidationException_returns400WithValidationErrors() {
        when(validException.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));
        when(fieldError.getDefaultMessage()).thenReturn("must not be blank");

        ResponseEntity<ApiResponse<Void>> response = handler.handleValidationException(validException);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().getStatus()).isEqualTo("error");
        assertThat(response.getBody().getError().getCode()).isEqualTo("VALIDATION_ERROR");
        assertThat(response.getBody().getError().getMessage()).contains("Validation failed");
    }

    @Test
    void handleConstraintViolation_returns400WithViolationDetails() {
        ConstraintViolation<?> violation = mock(ConstraintViolation.class);
        when(violation.getPropertyPath()).thenReturn(mock(jakarta.validation.Path.class));
        when(violation.getMessage()).thenReturn("size must be between 1 and 255");
        when(violation.getPropertyPath().toString()).thenReturn("name");

        ConstraintViolationException ex = new ConstraintViolationException("Validation failed", Set.of(violation));

        ResponseEntity<ApiResponse<Void>> response = handler.handleConstraintViolation(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().getStatus()).isEqualTo("error");
        assertThat(response.getBody().getError().getCode()).isEqualTo("VALIDATION_ERROR");
    }

    @Test
    void handleEntityNotFound_returns404() {
        EntityNotFoundException ex = new EntityNotFoundException("Entity not found");

        ResponseEntity<ApiResponse<Void>> response = handler.handleEntityNotFound(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody().getError().getCode()).isEqualTo("DATASET_NOT_FOUND");
    }

    @Test
    void handleGenericException_returns500() {
        Exception ex = new RuntimeException("Unexpected error");

        ResponseEntity<ApiResponse<Void>> response = handler.handleGenericException(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().getError().getCode()).isEqualTo("DB_ERROR");
        assertThat(response.getBody().getError().getMessage()).contains("Internal server error");
    }
}