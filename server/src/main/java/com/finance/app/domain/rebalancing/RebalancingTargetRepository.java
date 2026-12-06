package com.finance.app.domain.rebalancing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RebalancingTargetRepository extends JpaRepository<RebalancingTarget, Long> {
    List<RebalancingTarget> findByPortfolioId(Long portfolioId);
    Optional<RebalancingTarget> findByPortfolioIdAndAssetType(Long portfolioId, com.finance.app.domain.asset.AssetType assetType);
}
