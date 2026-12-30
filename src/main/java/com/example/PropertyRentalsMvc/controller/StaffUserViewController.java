package com.example.PropertyRentalsMvc.controller;

import com.example.PropertyRentalsMvc.model.StaffUser;
import com.example.PropertyRentalsMvc.service.StaffUserService;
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
@RequestMapping("/staff")
public class StaffUserViewController {

    private static final Logger logger = Logger.getLogger(StaffUserViewController.class);

    private final StaffUserService staffUserService;

    public StaffUserViewController(StaffUserService staffUserService) {
        this.staffUserService = staffUserService;
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "staff/login";
    }

    @GetMapping
    public String listStaffUsers(Model model) {
        try {
            model.addAttribute("staffUsers", staffUserService.getAllStaffUsers());
            return "staff/list";
        } catch (Exception e) {
            logger.error("Error loading staff users view.", e);
            model.addAttribute("errorMessage", "Unable to load staff accounts.");
            return "error";
        }
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("staffUser", new StaffUser());
        return "staff/form";
    }

    @PostMapping
    public String createStaffUser(@Valid @ModelAttribute("staffUser") StaffUser staffUser,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "staff/form";
        }
        try {
            staffUserService.createStaffUser(staffUser);
            redirectAttributes.addFlashAttribute("successMessage", "Staff user created successfully.");
            return "redirect:/staff";
        } catch (Exception e) {
            logger.error("Error creating staff user.", e);
            model.addAttribute("errorMessage", "Failed to create staff user: " + e.getMessage());
            return "staff/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            return staffUserService.getStaffUserById(id)
                    .map(user -> {
                        model.addAttribute("staffUser", user);
                        return "staff/form";
                    })
                    .orElseGet(() -> {
                        redirectAttributes.addFlashAttribute("errorMessage", "Staff user not found.");
                        return "redirect:/staff";
                    });
        } catch (Exception e) {
            logger.error("Error loading staff edit form for ID: " + id, e);
            model.addAttribute("errorMessage", "Unable to load staff edit form.");
            return "error";
        }
    }

    @PostMapping("/{id}")
    public String updateStaffUser(@PathVariable Long id,
                                  @Valid @ModelAttribute("staffUser") StaffUser staffUser,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "staff/form";
        }
        try {
            staffUserService.updateStaffUser(id, staffUser);
            redirectAttributes.addFlashAttribute("successMessage", "Staff user updated successfully.");
            return "redirect:/staff";
        } catch (Exception e) {
            logger.error("Error updating staff user ID: " + id, e);
            model.addAttribute("errorMessage", "Failed to update staff user.");
            return "staff/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteStaffUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            staffUserService.deleteStaffUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "Staff user deleted successfully.");
        } catch (Exception e) {
            logger.error("Error deleting staff user ID: " + id, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete staff user.");
        }
        return "redirect:/staff";
    }
}