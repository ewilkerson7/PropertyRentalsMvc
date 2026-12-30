package com.example.PropertyRentalsMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.PropertyRentalsMvc.controller.PropertyViewController;
import com.example.PropertyRentalsMvc.model.Property;
import com.example.PropertyRentalsMvc.service.FeatureService;
import com.example.PropertyRentalsMvc.service.PropertyService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PropertyViewController.class)
@AutoConfigureMockMvc(addFilters = false)
@SpringBootTest
class PropertyViewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PropertyService propertyService;

    @MockitoBean
    private FeatureService featureService;

    @Test
    void listProperties_ReturnsListView() throws Exception {
        Property p = new Property("3501 University Blvd E", 980, 2, 1, 1, new BigDecimal("1850.00"));
        p.setId(1L);

        when(propertyService.getAllProperties()).thenReturn(List.of(p));
        when(featureService.getAllFeatures()).thenReturn(List.of());

        mockMvc.perform(get("/properties"))
                .andExpect(status().isOk())
                .andExpect(view().name("properties/list"))
                .andExpect(model().attributeExists("properties", "features"));
    }

    @Test
    void viewPropertyDetails_Found_ReturnsDetailsView() throws Exception {
        Property p = new Property("3501 University Blvd E", 980, 2, 1, 1, new BigDecimal("1850.00"));
        p.setId(1L);

        when(propertyService.getPropertyById(1L)).thenReturn(Optional.of(p));
        when(featureService.getAllFeatures()).thenReturn(List.of());

        mockMvc.perform(get("/properties/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("properties/details"))
                .andExpect(model().attributeExists("property", "inquiry", "photo", "allFeatures"));
    }

    @Test
    void viewPropertyDetails_NotFound_RedirectsToProperties() throws Exception {
        when(propertyService.getPropertyById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/properties/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/properties"))
                .andExpect(flash().attributeExists("errorMessage"));
    }
}
