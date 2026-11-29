package com.primehaven.propertyservice;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {

    private final PropertyRepository propertyRepository;

    public PropertyController(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    // READ all properties; optionally filter by status.
    @GetMapping
    public ResponseEntity<List<Property>> getAllProperties(
            @RequestParam(name = "status", required = false) String status) {
        List<Property> properties = (status == null || status.isBlank())
                ? propertyRepository.findAll()
                : propertyRepository.findByStatusIgnoreCase(status);
        return ResponseEntity.ok(properties);
    }

    // READ one property by ID.
    @GetMapping("/{id}")
    public ResponseEntity<Property> getPropertyById(@PathVariable("id") Long id) {
        return propertyRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // CREATE a property.
    @PostMapping
    public ResponseEntity<Property> createProperty(@RequestBody Property property) {
        if (property.getStatus() == null || property.getStatus().isBlank()) {
            property.setStatus("AVAILABLE");
        } else {
            property.setStatus(property.getStatus().toUpperCase());
        }
        Property savedProperty = propertyRepository.save(property);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProperty);
    }

    // UPDATE an existing property.
    @PutMapping("/{id}")
    public ResponseEntity<Property> updateProperty(
            @PathVariable("id") Long id,
            @RequestBody Property propertyDetails) {
        return propertyRepository.findById(id)
                .map(existingProperty -> {
                    existingProperty.setTitle(propertyDetails.getTitle());
                    existingProperty.setPropertyType(propertyDetails.getPropertyType());
                    existingProperty.setAddress(propertyDetails.getAddress());
                    existingProperty.setCity(propertyDetails.getCity());
                    existingProperty.setPrice(propertyDetails.getPrice());
                    existingProperty.setDescription(propertyDetails.getDescription());
                    if (propertyDetails.getStatus() != null
                            && !propertyDetails.getStatus().isBlank()) {
                        existingProperty.setStatus(propertyDetails.getStatus().toUpperCase());
                    }
                    Property savedProperty = propertyRepository.save(existingProperty);
                    return ResponseEntity.ok(savedProperty);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // PARTIALLY UPDATE property status.
    @PatchMapping("/{id}/status")
    public ResponseEntity<Property> updatePropertyStatus(
            @PathVariable("id") Long id,
            @RequestParam(name = "value") String value) {
        return propertyRepository.findById(id)
                .map(property -> {
                    property.setStatus(value.toUpperCase());
                    Property savedProperty = propertyRepository.save(property);
                    return ResponseEntity.ok(savedProperty);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE a property.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProperty(@PathVariable("id") Long id) {
        if (!propertyRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        propertyRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
