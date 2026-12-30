package com.example.PropertyRentalsMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.PropertyRentalsMvc.model.Inquiry;
import com.example.PropertyRentalsMvc.model.Property;
import com.example.PropertyRentalsMvc.repository.InquiryRepository;
import com.example.PropertyRentalsMvc.repository.PropertyRepository;
import java.math.BigDecimal;
import java.util.Optional;

import com.example.PropertyRentalsMvc.service.InquiryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class InquiryServiceTest {

    @Mock
    private InquiryRepository inquiryRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @InjectMocks
    private InquiryService inquiryService;

    @Test
    void submitInquiry_Success() {
        Property property = new Property("123 Main St", 1000, 2, 1, 0, new BigDecimal("1500.00"));
        property.setId(1L);
        Inquiry inquiry = new Inquiry(null, "Jordan Taylor", "jordan@example.com", "301-555-0194", "Available?");

        when(propertyRepository.findById(1L)).thenReturn(Optional.of(property));
        when(inquiryRepository.save(inquiry)).thenReturn(inquiry);

        Inquiry saved = inquiryService.submitInquiry(1L, inquiry);

        assertNotNull(saved);
        assertEquals(property, saved.getProperty());
        verify(inquiryRepository, times(1)).save(inquiry);
    }

    @Test
    void submitInquiry_PropertyNotFound_ThrowsException() {
        Inquiry inquiry = new Inquiry(null, "Jordan Taylor", "jordan@example.com", "301-555-0194", "Available?");
        when(propertyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                inquiryService.submitInquiry(99L, inquiry));
        verify(inquiryRepository, never()).save(any());
    }
}
