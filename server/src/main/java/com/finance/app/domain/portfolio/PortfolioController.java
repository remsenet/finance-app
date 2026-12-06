package com.finance.app.domain.portfolio;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portfolios")
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioRepository portfolioRepository;

    @GetMapping
    @Transactional
    public ResponseEntity<List<Portfolio>> getPortfolios() {
        List<Portfolio> list = portfolioRepository.findAllByOrderByIdAsc();
        if (list.isEmpty()) {
            list = portfolioRepository.saveAll(List.of(
                    Portfolio.builder().name("포트폴리오 1").build(),
                    Portfolio.builder().name("포트폴리오 2").build(),
                    Portfolio.builder().name("포트폴리오 3").build()
            ));
        }
        return ResponseEntity.ok(list);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Portfolio> updatePortfolioName(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Portfolio portfolio = portfolioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 포트폴리오입니다. ID: " + id));
        String newName = body.get("name");
        if (newName != null && !newName.trim().isEmpty()) {
            portfolio.setName(newName.trim());
        }
        return ResponseEntity.ok(portfolioRepository.save(portfolio));
    }
}
