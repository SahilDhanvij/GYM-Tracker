package com.gymtracker.controller;

import com.gymtracker.dto.PlanGenerateRequest;
import com.gymtracker.dto.PlanRequest;
import com.gymtracker.dto.PlanResponse;
import com.gymtracker.service.PlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/plans")
@RequiredArgsConstructor
public class PlanController extends ApiControllerBase {

    private final PlanService planService;

    @PostMapping("/generate")
    public ResponseEntity<PlanResponse> generate(@Valid @RequestBody(required = false) PlanGenerateRequest request) {
        PlanGenerateRequest req = request == null ? new PlanGenerateRequest() : request;
        PlanResponse body = planService.generatePlan(currentUserId(), req);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping("/active")
    public ResponseEntity<PlanResponse> active() {
        return planService
                .getActivePlan(currentUserId())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public PlanResponse update(@PathVariable Long id, @Valid @RequestBody PlanRequest request) {
        return planService.updatePlan(currentUserId(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        planService.deletePlan(currentUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
