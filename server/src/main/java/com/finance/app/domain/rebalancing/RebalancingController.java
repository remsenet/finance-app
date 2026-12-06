package com.finance.app.domain.rebalancing;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rebalancing")
@RequiredArgsConstructor
public class RebalancingController {

    private final RebalancingTargetRepository rebalancingRepository;

    @GetMapping
    public ResponseEntity<List<RebalancingTarget>> getTargets(@RequestParam(required = false, defaultValue = "1") Long portfolioId) {
        return ResponseEntity.ok(rebalancingRepository.findByPortfolioId(portfolioId));
    }

    @PutMapping
    @Transactional
    public ResponseEntity<List<RebalancingTarget>> updateTargets(
            @RequestParam(required = false, defaultValue = "1") Long portfolioId,
            @RequestBody List<RebalancingTarget> targets) {
        List<RebalancingTarget> saved = targets.stream().map(t -> {
            RebalancingTarget existing = rebalancingRepository
                    .findByPortfolioIdAndAssetType(portfolioId, t.getAssetType())
                    .orElse(RebalancingTarget.builder()
                            .portfolioId(portfolioId)
                            .assetType(t.getAssetType())
                            .category(t.getCategory())
                            .build());
            existing.setTargetRatio(t.getTargetRatio());
            existing.setCategory(t.getCategory());
            return rebalancingRepository.save(existing);
        }).toList();
        return ResponseEntity.ok(saved);
    }
}
