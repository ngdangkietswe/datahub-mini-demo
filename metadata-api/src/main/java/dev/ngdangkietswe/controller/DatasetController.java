package dev.ngdangkietswe.controller;

import dev.ngdangkietswe.service.DatasetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author ngdangkietswe
 * @since 7/3/26
 */
@RestController
@RequestMapping("/api/datasets")
@RequiredArgsConstructor
public class DatasetController {

    private final DatasetService datasetService;

    @GetMapping
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", datasetService.findAll()
        ));
    }

    @GetMapping("/{name}")
    public ResponseEntity<?> findByName(@PathVariable String name) {
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", datasetService.findByName(name)
        ));
    }
}
