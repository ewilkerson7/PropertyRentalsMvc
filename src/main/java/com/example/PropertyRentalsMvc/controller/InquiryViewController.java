package com.example.PropertyRentalsMvc.controller;

import com.example.PropertyRentalsMvc.model.Inquiry;
import com.example.PropertyRentalsMvc.service.InquiryService;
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
@RequestMapping("/inquiries")
public class InquiryViewController {

    private static final Logger logger = Logger.getLogger(InquiryViewController.class);

    private final InquiryService inquiryService;

    public InquiryViewController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    @GetMapping
    public String listInquiries(Model model) {
        try {
            model.addAttribute("inquiries", inquiryService.getAllInquiries());
            return "inquiries/list";
        } catch (Exception e) {
            logger.error("Error loading inquiries view.", e);
            model.addAttribute("errorMessage", "Unable to load inquiries.");
            return "error";
        }
    }

    @PostMapping("/property/{propertyId}")
    public String submitInquiry(@PathVariable Long propertyId,
                                @Valid @ModelAttribute("inquiry") Inquiry inquiry,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill out all required inquiry fields properly.");
            return "redirect:/properties/" + propertyId;
        }
        try {
            inquiryService.submitInquiry(propertyId, inquiry);
            redirectAttributes.addFlashAttribute("successMessage", "Your inquiry has been sent to UMGC Property Rentals staff.");
        } catch (Exception e) {
            logger.error("Error submitting inquiry for property ID: " + propertyId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to submit inquiry. Please try again.");
        }
        return "redirect:/properties/" + propertyId;
    }

    @PostMapping("/{id}/delete")
    public String deleteInquiry(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            inquiryService.deleteInquiry(id);
            redirectAttributes.addFlashAttribute("successMessage", "Inquiry deleted successfully.");
        } catch (Exception e) {
            logger.error("Error deleting inquiry ID: " + id, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete inquiry.");
        }
        return "redirect:/inquiries";
    }
}
