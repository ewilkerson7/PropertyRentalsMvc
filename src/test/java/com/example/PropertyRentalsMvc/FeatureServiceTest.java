package com.example.PropertyRentalsMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.PropertyRentalsMvc.model.Feature;
import com.example.PropertyRentalsMvc.repository.FeatureRepository;
import java.util.Optional;

import com.example.PropertyRentalsMvc.service.FeatureService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class FeatureServiceTest {

    @Mock
    private FeatureRepository featureRepository;

    @InjectMocks
    private FeatureService featureService;

    @Test
    void createFeature_Success() {
        Feature feature = new Feature("Dishwasher", "Stainless steel");
        when(featureRepository.existsByNameIgnoreCase("Dishwasher")).thenReturn(false);
        when(featureRepository.save(feature)).thenReturn(feature);

        Feature created = featureService.createFeature(feature);

        assertEquals("Dishwasher", created.getName());
        verify(featureRepository, times(1)).save(feature);
    }

    @Test
    void createFeature_DuplicateName_ThrowsException() {
        Feature feature = new Feature("Dishwasher", "Stainless steel");
        when(featureRepository.existsByNameIgnoreCase("Dishwasher")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                featureService.createFeature(feature));
        verify(featureRepository, never()).save(any());
    }

    @Test
    void updateFeature_Success() {
        Feature existing = new Feature("Balcony", "Old desc");
        existing.setId(1L);
        Feature updated = new Feature("Private Balcony", "Overlooks courtyard");

        when(featureRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(featureRepository.save(existing)).thenReturn(existing);

        Feature result = featureService.updateFeature(1L, updated);

        assertEquals("Private Balcony", result.getName());
        assertEquals("Overlooks courtyard", result.getDescription());
    }
}
