package com.seksef.pgsbackend.controller;

import com.seksef.pgsbackend.dto.request.CreateOfferRequest;
import com.seksef.pgsbackend.dto.response.OfferResponse;
import com.seksef.pgsbackend.entity.User;
import com.seksef.pgsbackend.service.OfferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
@RequiredArgsConstructor
public class OfferController {

    private final OfferService offerService;

    @GetMapping
    public ResponseEntity<List<OfferResponse>> getAllActiveOffers() {
        return ResponseEntity.ok(offerService.getAllActiveOffers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OfferResponse> getOfferById(@PathVariable Long id) {
        return ResponseEntity.ok(offerService.getOfferById(id));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<List<OfferResponse>> getMyOffers(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(offerService.getOffersByCompany(user));
    }

    @PostMapping
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<OfferResponse> createOffer(@Valid @RequestBody CreateOfferRequest request,
                                                      @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(offerService.createOffer(request, user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<OfferResponse> updateOffer(@PathVariable Long id,
                                                      @Valid @RequestBody CreateOfferRequest request,
                                                      @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(offerService.updateOffer(id, request, user));
    }

    @PatchMapping("/{id}/close")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<Void> closeOffer(@PathVariable Long id, @AuthenticationPrincipal User user) {
        offerService.closeOffer(id, user);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
    public ResponseEntity<Void> deleteOffer(@PathVariable Long id, @AuthenticationPrincipal User user) {
        offerService.deleteOffer(id, user);
        return ResponseEntity.noContent().build();
    }
}
