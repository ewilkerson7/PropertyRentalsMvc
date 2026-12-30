package com.example.PropertyRentalsMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.PropertyRentalsMvc.model.Feature;
import com.example.PropertyRentalsMvc.model.Photo;
import com.example.PropertyRentalsMvc.model.Property;
import com.example.PropertyRentalsMvc.repository.FeatureRepository;
import com.example.PropertyRentalsMvc.repository.PhotoRepository;
import com.example.PropertyRentalsMvc.repository.PropertyRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.example.PropertyRentalsMvc.service.PropertyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class PropertyServiceTest {

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private FeatureRepository featureRepository;

    @Mock
    private PhotoRepository photoRepository;

    @InjectMocks
    private PropertyService propertyService;

    private Property sampleProperty;
    private Feature sampleFeature;

    @BeforeEach
    void setUp() {
        sampleProperty = new Property(
                "3501 University Blvd E, Adelphi, MD",
                980, 2, 1, 1, new BigDecimal("1850.00")
        );
        sampleProperty.setId(1L);

        sampleFeature = new Feature("Central Air", "Central heating and cooling");
        sampleFeature.setId(2L);
    }

    @Test
    void createProperty_Success() {
        when(propertyRepository.save(any(Property.class))).thenReturn(sampleProperty);

        Property created = propertyService.createProperty(sampleProperty);

        assertNotNull(created);
        assertEquals("3501 University Blvd E, Adelphi, MD", created.getAddress());
        verify(propertyRepository, times(1)).save(sampleProperty);
    }

    @Test
    void getAllProperties_ReturnsList() {
        when(propertyRepository.findAll()).thenReturn(List.of(sampleProperty));

        List<Property> result = propertyService.getAllProperties();

        assertEquals(1, result.size());
        verify(propertyRepository, times(1)).findAll();
    }

    @Test
    void getPropertyById_Found() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(sampleProperty));

        Optional<Property> found = propertyService.getPropertyById(1L);

        assertTrue(found.isPresent());
        assertEquals(1L, found.get().getId());
    }

    @Test
    void updateProperty_Success() {
        Property updatedData = new Property(
                "7421 Baltimore Ave, College Park, MD",
                1250, 3, 2, 0, new BigDecimal("2450.00")
        );
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(sampleProperty));
        when(propertyRepository.save(any(Property.class))).thenAnswer(inv -> inv.getArgument(0));

        Property result = propertyService.updateProperty(1L, updatedData);

        assertEquals("7421 Baltimore Ave, College Park, MD", result.getAddress());
        assertEquals(3, result.getBedrooms());
        assertEquals(new BigDecimal("2450.00"), result.getRentPerMonth());
    }

    @Test
    void updateProperty_NotFound_ThrowsException() {
        when(propertyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                propertyService.updateProperty(99L, sampleProperty));
    }

    @Test
    void deleteProperty_Success() {
        when(propertyRepository.existsById(1L)).thenReturn(true);

        propertyService.deleteProperty(1L);

        verify(propertyRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteProperty_NotFound_ThrowsException() {
        when(propertyRepository.existsById(99L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () ->
                propertyService.deleteProperty(99L));
        verify(propertyRepository, never()).deleteById(anyLong());
    }

    @Test
    void addFeatureToProperty_Success() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(sampleProperty));
        when(featureRepository.findById(2L)).thenReturn(Optional.of(sampleFeature));
        when(propertyRepository.save(any(Property.class))).thenReturn(sampleProperty);

        Property result = propertyService.addFeatureToProperty(1L, 2L);

        assertTrue(result.getFeatures().contains(sampleFeature));
        verify(propertyRepository, times(1)).save(sampleProperty);
    }

    @Test
    void addPhotoToProperty_Success() {
        Photo photo = new Photo("/images/living.jpg", "Living Room");
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(sampleProperty));
        when(photoRepository.save(any(Photo.class))).thenReturn(photo);

        Photo saved = propertyService.addPhotoToProperty(1L, photo);

        assertNotNull(saved);
        assertEquals(sampleProperty, photo.getProperty());
        verify(photoRepository, times(1)).save(photo);
    }
}