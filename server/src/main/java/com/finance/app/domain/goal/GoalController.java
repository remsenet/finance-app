package com.finance.app.domain.goal;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalRepository goalRepository;

    @GetMapping
    public ResponseEntity<Goal> getPrimaryGoal(@RequestParam(required = false, defaultValue = "1") Long portfolioId) {
        return goalRepository.findFirstByPortfolioIdOrderByIdAsc(portfolioId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping
    public ResponseEntity<Goal> updateGoal(
            @RequestParam(required = false, defaultValue = "1") Long portfolioId,
            @RequestBody Goal goal) {
        Long pid = goal.getPortfolioId() != null ? goal.getPortfolioId() : portfolioId;
        Goal target = goalRepository.findFirstByPortfolioIdOrderByIdAsc(pid).orElse(new Goal());
        target.setPortfolioId(pid);
        target.setGoalName(goal.getGoalName());
        target.setTargetAmount(goal.getTargetAmount());
        target.setCurrentSeed(goal.getCurrentSeed());
        target.setMonthlyContribution(goal.getMonthlyContribution());
        target.setExpectedReturnRate(goal.getExpectedReturnRate());
        target.setDurationYears(goal.getDurationYears());
        return ResponseEntity.ok(goalRepository.save(target));
    }
}
