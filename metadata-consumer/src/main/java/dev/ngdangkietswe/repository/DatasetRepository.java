package dev.ngdangkietswe.repository;

import dev.ngdangkietswe.entity.DatasetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author ngdangkietswe
 * @since 7/3/26
 */
@Repository
public interface DatasetRepository extends JpaRepository<DatasetEntity, Long> {
}
