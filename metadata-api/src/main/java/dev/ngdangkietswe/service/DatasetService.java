package dev.ngdangkietswe.service;

import dev.ngdangkietswe.common.entity.DatasetEntity;
import dev.ngdangkietswe.common.exception.ApiException;
import dev.ngdangkietswe.common.exception.ErrorCode;
import dev.ngdangkietswe.common.repository.DatasetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author ngdangkietswe
 * @since 7/3/26
 */
@Service
@RequiredArgsConstructor
public class DatasetService {

    private final DatasetRepository datasetRepository;

    public List<DatasetEntity> findAll() {
        return datasetRepository.findAll();
    }

    public DatasetEntity findByName(String name) {
        return datasetRepository.findByName(name)
                .orElseThrow(() -> new ApiException(ErrorCode.DATASET_NOT_FOUND, "Dataset not found: " + name));
    }
}
