package dev.ngdangkietswe.service;

import dev.ngdangkietswe.entity.DatasetEntity;
import dev.ngdangkietswe.repository.DatasetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Optional;

/**
 * @author ngdangkietswe
 * @since 7/3/26
 */
@Service
@RequiredArgsConstructor
public class DatasetService {

    private final DatasetRepository datasetRepository;

    public Collection<DatasetEntity> findAll() {
        return datasetRepository.findAll();
    }

    public DatasetEntity findByName(String name) {
        Optional<DatasetEntity> datasetOpt = datasetRepository.findByName(name);
        return datasetOpt.orElseThrow(() -> new RuntimeException("Dataset not found: " + name));
    }
}
