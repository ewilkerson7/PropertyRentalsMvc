package com.example.PropertyRentalsMvc.controller;

import com.example.PropertyRentalsMvc.model.Feature;
import com.example.PropertyRentalsMvc.service.FeatureService;
import jakarta.validation.Valid;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/features")
public class FeatureViewController {

    private static final Logger logger = Logger.getLogger(FeatureViewController.class);

    private final FeatureService featureService;

    public FeatureViewController(FeatureService featureService) {
        this.featureService = featureService;
    }

    @GetMapping
    public String listFeatures(Model model) {
        try {
            model.addAttribute("features", featureService.getAllFeatures());
            model.addAttribute("feature", new Feature());
            return "features/list";
        } catch (Exception e) {
            logger.error("Error loading features view.", e);
            model.addAttribute("errorMessage", "Unable to load features.");
            return "error";
        }
    }

    @PostMapping
    public String createFeature(@Valid @ModelAttribute("feature") Feature feature,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("features", featureService.getAllFeatures());
            return "features/list";
        }
        try {
            featureService.createFeature(feature);
            redirectAttributes.addFlashAttribute("successMessage", "Feature added successfully.");
            return "redirect:/features";
        } catch (Exception e) {
            logger.error("Error creating feature from form.", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create feature: " + e.getMessage());
            return "redirect:/features";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            return featureService.getFeatureById(id)
                    .map(feature -> {
                        model.addAttribute("feature", feature);
                        return "features/edit";
                    })
                    .orElseGet(() -> {
                        redirectAttributes.addFlashAttribute("errorMessage", "Feature not found with ID: " + id);
                        return "redirect:/features";
                    });
        } catch (Exception e) {
            logger.error("Error loading feature edit form for ID: " + id, e);
            model.addAttribute("errorMessage", "Unable to load feature edit form.");
            return "error";
        }
    }

    @PostMapping("/{id}")
    public String updateFeature(@PathVariable Long id,
                                @Valid @ModelAttribute("feature") Feature feature,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "features/edit";
        }
        try {
            featureService.updateFeature(id, feature);
            redirectAttributes.addFlashAttribute("successMessage", "Feature updated successfully.");
            return "redirect:/features";
        } catch (Exception e) {
            logger.error("Error updating feature ID: " + id, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update feature.");
            return "redirect:/features";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteFeature(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            featureService.deleteFeature(id);
            redirectAttributes.addFlashAttribute("successMessage", "Feature deleted successfully.");
        } catch (Exception e) {
            logger.error("Error deleting feature ID: " + id, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete feature.");
        }
        return "redirect:/features";
    }
}
