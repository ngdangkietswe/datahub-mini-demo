package dev.ngdangkietswe.common.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatasetEvent {

    @NotBlank
    @Size(max = 255)
    @JsonProperty("name")
    private String name;

    @Size(max = 255)
    @JsonProperty("owner")
    private String owner;

    @Size(max = 1000)
    @JsonProperty("description")
    private String description;

    @Valid
    @JsonProperty("schema")
    private List<DatasetSchema> schema;

    @JsonProperty("upstream")
    private List<String> upstream;
}