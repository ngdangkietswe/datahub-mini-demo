package dev.ngdangkietswe.common.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatasetSchema {

    @NotBlank
    @Size(max = 128)
    @JsonProperty("field_name")
    private String fieldName;

    @NotNull
    @JsonProperty("field_type")
    private FieldType fieldType;
}