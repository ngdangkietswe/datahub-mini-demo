package dev.ngdangkietswe.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * @author ngdangkietswe
 * @since 8/3/26
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "dataset_schema")
public class DatasetSchemaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long datasetId;
    private String fieldName;
    private String fieldType;
}
