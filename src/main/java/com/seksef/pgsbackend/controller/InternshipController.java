package com.seksef.pgsbackend.controller;

import com.seksef.pgsbackend.dto.request.CreateInternshipRequest;
import com.seksef.pgsbackend.dto.response.InternshipResponse;
import com.seksef.pgsbackend.entity.User;
import com.seksef.pgsbackend.enums.InternshipStatus;
import com.seksef.pgsbackend.service.InternshipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/internships")
@RequiredArgsConstructor
public class InternshipController {

    private final InternshipService internshipService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InternshipResponse> create(@Valid @RequestBody CreateInternshipRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(internshipService.createInternship(request));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<InternshipResponse>> getAll() {
        return ResponseEntity.ok(internshipService.getAllInternships());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<InternshipResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(internshipService.getById(id));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<InternshipResponse>> getMyInternships(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(internshipService.getMyInternships(user));
    }

    @GetMapping("/supervised")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<List<InternshipResponse>> getSupervised(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(internshipService.getMySupervisedInternships(user));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPERVISOR')")
    public ResponseEntity<InternshipResponse> updateStatus(@PathVariable Long id,
                                                            @RequestBody Map<String, String> body) {
        InternshipStatus status = InternshipStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(internshipService.updateStatus(id, status));
    }

    @PatchMapping("/{id}/notes")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<InternshipResponse> addNotes(@PathVariable Long id,
                                                        @RequestBody Map<String, String> body,
                                                        @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(internshipService.addSupervisorNotes(id, body.get("notes"), user));
    }
}
