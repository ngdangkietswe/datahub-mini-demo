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
@Table(name = "dataset_linage")
public class DatasetLinageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long datasetId;
    private String upstreamDataset;
}
