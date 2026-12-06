package com.finance.app.domain.seed;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/seed")
@RequiredArgsConstructor
public class SeedController {

    private final SeedService seedService;

    @PostMapping("/reset")
    public ResponseEntity<Map<String, Object>> resetDefaultData(
            @RequestParam(required = false, defaultValue = "1") Long portfolioId) {
        return ResponseEntity.ok(seedService.resetAndLoadDefaultData(portfolioId));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearAllData(
            @RequestParam(required = false) Long portfolioId) {
        return ResponseEntity.ok(seedService.clearAllData(portfolioId));
    }
}
