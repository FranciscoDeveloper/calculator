package com.raven.calculator.controller;

import com.raven.calculator.entities.Operation;
import com.raven.calculator.enums.OperationType;
import com.raven.calculator.model.Response;
import com.raven.calculator.service.HistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("history")
    public ResponseEntity<Page<Operation>> getHistory(
            @RequestParam(required = false) OperationType operation,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Operation> result = historyService.getHistory(operation, startDate, endDate, pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("history/{id}")
    public ResponseEntity<?> getHistoryById(@PathVariable Long id) {
        Optional<Operation> operation = historyService.getOperationById(id);
        if (operation.isPresent()) {
            return ResponseEntity.ok(operation.get());
        }
        return ResponseEntity.status(404).body(
                Response.builder().status("404").message("Operation not found").detail("[]").build()
        );
    }

    @DeleteMapping("history/{id}")
    public ResponseEntity<Response> deleteHistory(@PathVariable Long id) {
        if (!historyService.existsById(id)) {
            return ResponseEntity.status(404).body(
                    Response.builder().status("404").message("Operation not found").detail("[]").build()
            );
        }
        historyService.deleteOperation(id);
        return ResponseEntity.ok(
                Response.builder().status("200").message("Operation deleted successfully").detail("[]").build()
        );
    }
}
