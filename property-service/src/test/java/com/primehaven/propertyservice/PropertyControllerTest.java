
package com.primehaven.propertyservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PropertyControllerTest {

    @Mock
    private PropertyRepository repo;

    @InjectMocks
    private PropertyController controller;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
    }

    private Property sampleProperty() {
        Property p = new Property();
        p.setTitle("Luxury Apartment");
        p.setPropertyType("Apartment");
        p.setAddress("Madhapur");
        p.setCity("Hyderabad");
        p.setPrice(new BigDecimal("8500000"));
        p.setStatus("AVAILABLE");
        p.setDescription("Premium 3BHK apartment");
        return p;
    }

    @Test
    void getAllPropertiesTest() throws Exception {
        when(repo.findAll()).thenReturn(List.of(sampleProperty()));

        mockMvc.perform(get("/api/properties"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Luxury Apartment"));

        verify(repo, times(1)).findAll();
    }

    @Test
    void getPropertyByIdTest() throws Exception {
        Property p = sampleProperty();
        when(repo.findById(1L)).thenReturn(Optional.of(p));

        mockMvc.perform(get("/api/properties/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Luxury Apartment"));
    }

    @Test
    void getPropertyNotFoundTest() throws Exception {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/properties/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createPropertyTest() throws Exception {
        Property p = sampleProperty();

        when(repo.save(any(Property.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/properties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(p)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Luxury Apartment"));

        verify(repo, times(1)).save(any(Property.class));
    }

    @Test
    void updatePropertyTest() throws Exception {
        Property existing = sampleProperty();
        Property updated = sampleProperty();
        updated.setTitle("Updated Premium Apartment");

        when(repo.findById(1L)).thenReturn(Optional.of(existing));
        when(repo.save(any(Property.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(put("/api/properties/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Updated Premium Apartment"));
    }

    @Test
    void deletePropertyTest() throws Exception {
        when(repo.existsById(1L)).thenReturn(true);
        doNothing().when(repo).deleteById(1L);

        mockMvc.perform(delete("/api/properties/1"))
                .andExpect(status().isNoContent());

        verify(repo, times(1)).deleteById(1L);
    }
}

