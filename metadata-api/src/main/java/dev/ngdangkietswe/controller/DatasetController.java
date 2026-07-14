package dev.ngdangkietswe.controller;

import dev.ngdangkietswe.common.response.ApiResponse;
import dev.ngdangkietswe.service.DatasetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author ngdangkietswe
 * @since 7/3/26
 */
@RestController
@RequestMapping("/api/v1/datasets")
@RequiredArgsConstructor
public class DatasetController {

    private final DatasetService datasetService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<dev.ngdangkietswe.common.entity.DatasetEntity>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(datasetService.findAll()));
    }

    @GetMapping("/{name}")
    public ResponseEntity<ApiResponse<dev.ngdangkietswe.common.entity.DatasetEntity>> findByName(@PathVariable String name) {
        return ResponseEntity.ok(ApiResponse.success(datasetService.findByName(name)));
    }
}
