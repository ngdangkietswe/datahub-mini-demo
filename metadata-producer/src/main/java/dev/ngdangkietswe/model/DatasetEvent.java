package dev.ngdangkietswe.model;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * @author ngdangkietswe
 * @since 7/3/26
 */
@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class DatasetEvent implements Serializable {

    private String name;
    private String owner;
    private String description;
    private List<DatasetSchema> schema;
    private List<String> upstream;

    @Getter
    @Setter
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class DatasetSchema implements Serializable {
        private String fieldName;
        private String fieldType;
    }
}
