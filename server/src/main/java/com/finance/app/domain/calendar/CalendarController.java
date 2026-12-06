package com.finance.app.domain.calendar;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
public class CalendarController {

    private final CalendarEventRepository calendarRepository;

    @GetMapping
    public ResponseEntity<List<CalendarEvent>> getAllEvents(@RequestParam(required = false, defaultValue = "1") Long portfolioId) {
        return ResponseEntity.ok(calendarRepository.findByPortfolioIdOrderByEventDateAsc(portfolioId));
    }

    @PostMapping
    public ResponseEntity<CalendarEvent> createEvent(@RequestBody CalendarEvent event) {
        if (event.getPortfolioId() == null) event.setPortfolioId(1L);
        return ResponseEntity.ok(calendarRepository.save(event));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable String id) {
        calendarRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
