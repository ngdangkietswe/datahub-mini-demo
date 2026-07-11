package dev.ngdangkietswe.repository;

import dev.ngdangkietswe.entity.DatasetSchemaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author ngdangkietswe
 * @since 8/3/26
 */
@Repository
public interface DatasetSchemaRepository extends JpaRepository<DatasetSchemaEntity, Long> {
}
