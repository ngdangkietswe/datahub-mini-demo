package dev.ngdangkietswe.common.repository;

import dev.ngdangkietswe.common.entity.DatasetLineageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface DatasetLineageRepository extends JpaRepository<DatasetLineageEntity, Long> {

    List<DatasetLineageEntity> findByDatasetId(Long datasetId);

    @Modifying
    @Transactional
    @Query("DELETE FROM DatasetLineageEntity dle WHERE dle.datasetId = :datasetId")
    void deleteByDatasetId(Long datasetId);
}