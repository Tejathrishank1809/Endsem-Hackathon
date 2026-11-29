
package com.primehaven.visitservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class VisitControllerTest {

    @Mock
    private VisitRepository repo;

    @InjectMocks
    private VisitController controller;

    private Visit visit;

    @BeforeEach
    void setUp() {
        visit = new Visit();
        visit.setPropertyId(1L);
        visit.setCustomerName("Rahul");
        visit.setCustomerEmail("rahul@example.com");
        visit.setVisitAt(LocalDateTime.of(2026, 12, 2, 10, 30));
        visit.setStatus("SCHEDULED");
    }

    @Test
    void testGetAllVisits() {
        when(repo.findAll()).thenReturn(List.of(visit));

        List<Visit> result = controller.all();

        assertEquals(1, result.size());
        assertEquals("Rahul", result.get(0).getCustomerName());
        verify(repo).findAll();
    }

    @Test
    void testGetVisitById() {
        when(repo.findById(1L)).thenReturn(Optional.of(visit));

        ResponseEntity<Visit> response = controller.one(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Rahul", response.getBody().getCustomerName());
    }

    @Test
    void testGetVisitByIdNotFound() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<Visit> response = controller.one(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testGetVisitsByProperty() {
        when(repo.findByPropertyId(1L)).thenReturn(List.of(visit));

        List<Visit> result = controller.byProperty(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getPropertyId());
        verify(repo).findByPropertyId(1L);
    }

    @Test
    void testCreateVisit() {
        when(repo.save(any(Visit.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<?> response = controller.create(visit);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Visit savedVisit = (Visit) response.getBody();
        assertEquals("SCHEDULED", savedVisit.getStatus());
        verify(repo).save(visit);
    }

    @Test
    void testCreateVisitWithMissingPropertyId() {
        visit.setPropertyId(null);

        ResponseEntity<?> response = controller.create(visit);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(repo, never()).save(any(Visit.class));
    }

    @Test
    void testCreateVisitWithMissingVisitTime() {
        visit.setVisitAt(null);

        ResponseEntity<?> response = controller.create(visit);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(repo, never()).save(any(Visit.class));
    }
}
