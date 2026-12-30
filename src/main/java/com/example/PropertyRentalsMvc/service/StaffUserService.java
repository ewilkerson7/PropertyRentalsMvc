package com.example.PropertyRentalsMvc.service;

import java.util.List;
import java.util.Optional;

import com.example.PropertyRentalsMvc.model.StaffUser;
import com.example.PropertyRentalsMvc.repository.StaffUserRepository;
import org.apache.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StaffUserService {

    private static final Logger logger = Logger.getLogger(StaffUserService.class);

    private final StaffUserRepository staffUserRepository;

    // Add field & constructor parameter in StaffUserService.java:
    private final PasswordEncoder passwordEncoder;

    public StaffUserService(StaffUserRepository staffUserRepository, PasswordEncoder passwordEncoder) {
        this.staffUserRepository = staffUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public StaffUser createStaffUser(StaffUser staffUser) {
        try {
            if (staffUserRepository.existsByUsername(staffUser.getUsername())) {
                throw new IllegalArgumentException("Username already taken: " + staffUser.getUsername());
            }
            logger.info("Creating staff user: " + staffUser.getUsername());

            // In createStaffUser(StaffUser staffUser):
            staffUser.setPasswordHash(passwordEncoder.encode(staffUser.getPasswordHash()));
            return staffUserRepository.save(staffUser);
        } catch (IllegalArgumentException e) {
            logger.warn("Create staff user failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while creating staff user: " + staffUser.getUsername(), e);
            throw new RuntimeException("Failed to create staff user due to a database error.", e);
        }
    }

    @Transactional(readOnly = true)
    public List<StaffUser> getAllStaffUsers() {
        try {
            return staffUserRepository.findAll();
        } catch (DataAccessException e) {
            logger.error("Database error while retrieving all staff users.", e);
            throw new RuntimeException("Failed to retrieve staff users.", e);
        }
    }

    @Transactional(readOnly = true)
    public Optional<StaffUser> getStaffUserById(Long id) {
        try {
            return staffUserRepository.findById(id);
        } catch (DataAccessException e) {
            logger.error("Database error while retrieving staff user ID: " + id, e);
            throw new RuntimeException("Failed to retrieve staff user with ID: " + id, e);
        }
    }

    @Transactional(readOnly = true)
    public Optional<StaffUser> getByUsername(String username) {
        try {
            return staffUserRepository.findByUsername(username);
        } catch (DataAccessException e) {
            logger.error("Database error while retrieving staff user by username: " + username, e);
            throw new RuntimeException("Failed to retrieve staff user by username.", e);
        }
    }

    public StaffUser updateStaffUser(Long id, StaffUser updatedData) {
        try {
            StaffUser existing = staffUserRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Staff user not found with ID: " + id));

            existing.setFullName(updatedData.getFullName());
            existing.setRole(updatedData.getRole());
            // In updateStaffUser(Long id, StaffUser updatedData):
            if (updatedData.getPasswordHash() != null && !updatedData.getPasswordHash().isBlank()) {
                existing.setPasswordHash(passwordEncoder.encode(updatedData.getPasswordHash()));
            }
            logger.info("Updated staff user ID: " + id);
            return staffUserRepository.save(existing);
        } catch (IllegalArgumentException e) {
            logger.warn("Update staff user failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while updating staff user ID: " + id, e);
            throw new RuntimeException("Failed to update staff user due to a database error.", e);
        }
    }

    public void deleteStaffUser(Long id) {
        try {
            if (!staffUserRepository.existsById(id)) {
                throw new IllegalArgumentException("Staff user not found with ID: " + id);
            }
            staffUserRepository.deleteById(id);
            logger.info("Deleted staff user ID: " + id);
        } catch (IllegalArgumentException e) {
            logger.warn("Delete staff user failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while deleting staff user ID: " + id, e);
            throw new RuntimeException("Failed to delete staff user due to a database error.", e);
        }
    }
}
