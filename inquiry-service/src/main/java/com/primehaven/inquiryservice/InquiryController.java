
package com.primehaven.inquiryservice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/inquiries")
public class InquiryController {

    private final InquiryRepository repo;
    private final PropertyClient properties;
    private final VisitClient visits;

    public InquiryController(
            InquiryRepository repo,
            PropertyClient properties,
            VisitClient visits) {
        this.repo = repo;
        this.properties = properties;
        this.visits = visits;
    }

    // Only AGENT users can cancel or resolve inquiries
    private void requireAgent(Authentication authentication) {
        if (!(authentication instanceof JwtAuthenticationToken jwt)
                || !"AGENT".equalsIgnoreCase(
                        jwt.getToken().getClaimAsString("role"))) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only agents can perform this operation");
        }
    }

    // Get all inquiries
    @GetMapping
    public List<Inquiry> all() {
        return repo.findAll();
    }

    // Get inquiry by ID
    @GetMapping("/{id}")
    public ResponseEntity<Inquiry> one(
            @PathVariable("id") Long id) {

        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Create new inquiry
    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody Inquiry inquiry) {

        try {
            Map<String, Object> property =
                    properties.getProperty(inquiry.getPropertyId());

            if (!"AVAILABLE".equalsIgnoreCase(
                    String.valueOf(property.get("status")))) {

                return ResponseEntity.badRequest().body(
                        Map.of("error", "Property is not available"));
            }

            inquiry.setStatus("OPEN");
            inquiry.setCancellationReason(null);
            inquiry.setCancelledAt(null);
            inquiry.setResolvedAt(null);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(repo.save(inquiry));

        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to validate property. Check propertyId and Property Service",
                    ex);
        }
    }

    // Agent cancels an inquiry with a reason
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<?> cancelInquiry(
            @PathVariable("id") Long id,
            @RequestBody Map<String, String> request,
            Authentication authentication) {

        requireAgent(authentication);

        Inquiry inquiry = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inquiry not found"));

        if (!"OPEN".equalsIgnoreCase(inquiry.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only OPEN inquiries can be cancelled");
        }

        String reason = request.get("reason");

        if (reason == null || reason.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cancellation reason is required");
        }

        inquiry.setStatus("CANCELLED");
        inquiry.setCancellationReason(reason.trim());
        inquiry.setCancelledAt(LocalDateTime.now());

        return ResponseEntity.ok(repo.save(inquiry));
    }

    // Agent resolves an inquiry
    @PatchMapping("/{id}/resolve")
    public ResponseEntity<?> resolveInquiry(
            @PathVariable("id") Long id,
            Authentication authentication) {

        requireAgent(authentication);

        Inquiry inquiry = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inquiry not found"));

        if (!"OPEN".equalsIgnoreCase(inquiry.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only OPEN inquiries can be resolved");
        }

        inquiry.setStatus("RESOLVED");
        inquiry.setResolvedAt(LocalDateTime.now());

        return ResponseEntity.ok(repo.save(inquiry));
    }

    // Schedule a property visit for an inquiry
    @PostMapping("/{id}/schedule-visit")
    public ResponseEntity<?> schedule(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> request) {

        Inquiry inquiry = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inquiry not found"));

        if (!"OPEN".equalsIgnoreCase(inquiry.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot schedule a visit for a closed inquiry");
        }

        Map<String, Object> visit = new HashMap<>();

        visit.put("propertyId", inquiry.getPropertyId());
        visit.put("customerName", inquiry.getCustomerName());
        visit.put("customerEmail", inquiry.getEmail());
        visit.put("visitAt", request.get("visitAt"));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(visits.createVisit(visit));
    }
}

