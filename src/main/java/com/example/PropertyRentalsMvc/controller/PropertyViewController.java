package com.example.PropertyRentalsMvc.controller;

import com.example.PropertyRentalsMvc.model.Inquiry;
import com.example.PropertyRentalsMvc.model.Photo;
import com.example.PropertyRentalsMvc.model.Property;
import com.example.PropertyRentalsMvc.service.FeatureService;
import com.example.PropertyRentalsMvc.service.PropertyService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/properties")
public class PropertyViewController {

    private static final Logger logger = Logger.getLogger(PropertyViewController.class);

    private final PropertyService propertyService;
    private final FeatureService featureService;

    public PropertyViewController(PropertyService propertyService,
                                  FeatureService featureService) {
        this.propertyService = propertyService;
        this.featureService = featureService;
    }

    @GetMapping
    public String listProperties(Model model) {
        try {
            model.addAttribute("properties", propertyService.getAllProperties());
            model.addAttribute("features", featureService.getAllFeatures());
            return "properties/list";
        } catch (Exception e) {
            logger.error("Error loading property list view.", e);
            model.addAttribute("errorMessage", "Unable to load properties at this time.");
            return "error";
        }
    }

    @GetMapping("/search")
    public String searchProperties(
            @RequestParam(required = false) BigDecimal minRent,
            @RequestParam(required = false) BigDecimal maxRent,
            @RequestParam(required = false) Integer minBedrooms,
            @RequestParam(required = false) Integer minFullBaths,
            @RequestParam(required = false) Integer minSqFt,
            @RequestParam(required = false) String featureName,
            Model model) {
        try {
            List<Property> results = propertyService.searchProperties(
                    minRent, maxRent, minBedrooms, minFullBaths, minSqFt, featureName);
            model.addAttribute("properties", results);
            model.addAttribute("features", featureService.getAllFeatures());
            return "properties/list";
        } catch (Exception e) {
            logger.error("Error searching properties in view controller.", e);
            model.addAttribute("errorMessage", "An error occurred while searching properties.");
            return "error";
        }
    }

    @GetMapping("/{id}")
    public String viewPropertyDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            return propertyService.getPropertyById(id)
                    .map(property -> {
                        model.addAttribute("property", property);
                        model.addAttribute("inquiry", new Inquiry());
                        model.addAttribute("photo", new Photo());
                        model.addAttribute("allFeatures", featureService.getAllFeatures());
                        return "properties/details";
                    })
                    .orElseGet(() -> {
                        redirectAttributes.addFlashAttribute("errorMessage", "Property not found with ID: " + id);
                        return "redirect:/properties";
                    });
        } catch (Exception e) {
            logger.error("Error loading property details for ID: " + id, e);
            model.addAttribute("errorMessage", "Unable to load property details.");
            return "error";
        }
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        try {
            model.addAttribute("property", new Property());
            model.addAttribute("features", featureService.getAllFeatures());
            return "properties/form";
        } catch (Exception e) {
            logger.error("Error opening new property form.", e);
            model.addAttribute("errorMessage", "Unable to open property form.");
            return "error";
        }
    }

    @PostMapping
    public String createProperty(@Valid @ModelAttribute("property") Property property,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("features", featureService.getAllFeatures());
            return "properties/form";
        }
        try {
            Property saved = propertyService.createProperty(property);
            redirectAttributes.addFlashAttribute("successMessage", "Property created successfully.");
            return "redirect:/properties/" + saved.getId();
        } catch (Exception e) {
            logger.error("Error creating property from form.", e);
            model.addAttribute("errorMessage", "Failed to create property: " + e.getMessage());
            model.addAttribute("features", featureService.getAllFeatures());
            return "properties/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            return propertyService.getPropertyById(id)
                    .map(property -> {
                        model.addAttribute("property", property);
                        model.addAttribute("features", featureService.getAllFeatures());
                        return "properties/form";
                    })
                    .orElseGet(() -> {
                        redirectAttributes.addFlashAttribute("errorMessage", "Property not found with ID: " + id);
                        return "redirect:/properties";
                    });
        } catch (Exception e) {
            logger.error("Error opening edit form for property ID: " + id, e);
            model.addAttribute("errorMessage", "Unable to load edit form.");
            return "error";
        }
    }

    @PostMapping("/{id}")
    public String updateProperty(@PathVariable Long id,
                                 @Valid @ModelAttribute("property") Property property,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("features", featureService.getAllFeatures());
            return "properties/form";
        }
        try {
            propertyService.updateProperty(id, property);
            redirectAttributes.addFlashAttribute("successMessage", "Property updated successfully.");
            return "redirect:/properties/" + id;
        } catch (Exception e) {
            logger.error("Error updating property ID: " + id, e);
            model.addAttribute("errorMessage", "Failed to update property: " + e.getMessage());
            model.addAttribute("features", featureService.getAllFeatures());
            return "properties/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteProperty(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            propertyService.deleteProperty(id);
            redirectAttributes.addFlashAttribute("successMessage", "Property deleted successfully.");
        } catch (Exception e) {
            logger.error("Error deleting property ID: " + id, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete property.");
        }
        return "redirect:/properties";
    }

    @PostMapping("/{propertyId}/features/add")
    public String addFeature(@PathVariable Long propertyId,
                             @RequestParam Long featureId,
                             RedirectAttributes redirectAttributes) {
        try {
            propertyService.addFeatureToProperty(propertyId, featureId);
            redirectAttributes.addFlashAttribute("successMessage", "Feature added to property.");
        } catch (Exception e) {
            logger.error("Error adding feature to property ID: " + propertyId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to add feature.");
        }
        return "redirect:/properties/" + propertyId;
    }

    @PostMapping("/{propertyId}/features/{featureId}/remove")
    public String removeFeature(@PathVariable Long propertyId,
                                @PathVariable Long featureId,
                                RedirectAttributes redirectAttributes) {
        try {
            propertyService.removeFeatureFromProperty(propertyId, featureId);
            redirectAttributes.addFlashAttribute("successMessage", "Feature removed from property.");
        } catch (Exception e) {
            logger.error("Error removing feature from property ID: " + propertyId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to remove feature.");
        }
        return "redirect:/properties/" + propertyId;
    }

    @PostMapping("/{propertyId}/photos")
    public String addPhoto(@PathVariable Long propertyId,
                           @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                           @RequestParam(value = "imageUrl", required = false) String imageUrl,
                           @RequestParam(value = "caption", required = false) String caption,
                           RedirectAttributes redirectAttributes) {
        try {
            String finalUrl = null;

            if (imageFile != null && !imageFile.isEmpty()) {
                // Basic content-type check
                String contentType = imageFile.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Only image files are allowed.");
                    return "redirect:/properties/" + propertyId;
                }

                Path uploadDir = Paths.get("src/main/resources/static/uploads").toAbsolutePath().normalize();
                Files.createDirectories(uploadDir);

                String original = imageFile.getOriginalFilename();
                String ext = (original != null && original.contains("."))
                        ? original.substring(original.lastIndexOf("."))
                        : ".jpg";
               String filename = UUID.randomUUID() + ext;

                Files.copy(imageFile.getInputStream(), uploadDir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
                finalUrl = "/uploads/" + filename;
            } else if (imageUrl != null && !imageUrl.isBlank()) {
                finalUrl = imageUrl.trim();
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Please upload an image file or enter an image URL.");
                return "redirect:/properties/" + propertyId;
            }

            Photo photo = new Photo(finalUrl, caption);
            propertyService.addPhotoToProperty(propertyId, photo);
            redirectAttributes.addFlashAttribute("successMessage", "Photo added successfully.");
        } catch (Exception e) {
            logger.error("Error adding photo to property ID: " + propertyId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to add photo.");
        }
        return "redirect:/properties/" + propertyId;
    }

    @PostMapping("/{propertyId}/photos/{photoId}/delete")
    public String deletePhoto(@PathVariable Long propertyId,
                              @PathVariable Long photoId,
                              RedirectAttributes redirectAttributes) {
        try {
            propertyService.deletePhoto(photoId);
            redirectAttributes.addFlashAttribute("successMessage", "Photo deleted successfully.");
        } catch (Exception e) {
            logger.error("Error deleting photo ID: " + photoId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete photo.");
        }
        return "redirect:/properties/" + propertyId;
    }
}
