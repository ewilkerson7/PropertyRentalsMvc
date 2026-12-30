package com.example.PropertyRentalsMvc.service;

import java.util.List;
import java.util.Optional;

import com.example.PropertyRentalsMvc.model.Inquiry;
import com.example.PropertyRentalsMvc.model.Property;
import com.example.PropertyRentalsMvc.repository.InquiryRepository;
import com.example.PropertyRentalsMvc.repository.PropertyRepository;
import org.apache.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InquiryService {

    private static final Logger logger = Logger.getLogger(InquiryService.class);

    private final InquiryRepository inquiryRepository;
    private final PropertyRepository propertyRepository;

    public InquiryService(InquiryRepository inquiryRepository,
                          PropertyRepository propertyRepository) {
        this.inquiryRepository = inquiryRepository;
        this.propertyRepository = propertyRepository;
    }

    public Inquiry submitInquiry(Long propertyId, Inquiry inquiry) {
        try {
            Property property = propertyRepository.findById(propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Property not found with ID: " + propertyId));
            inquiry.setProperty(property);
            logger.info("Submitting inquiry for property ID: " + propertyId + " from " + inquiry.getSenderEmail());
            return inquiryRepository.save(inquiry);
        } catch (IllegalArgumentException e) {
            logger.warn("Submit inquiry failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while submitting inquiry for property ID: " + propertyId, e);
            throw new RuntimeException("Failed to submit inquiry due to a database error.", e);
        }
    }

    @Transactional(readOnly = true)
    public List<Inquiry> getAllInquiries() {
        try {
            return inquiryRepository.findAll();
        } catch (DataAccessException e) {
            logger.error("Database error while retrieving all inquiries.", e);
            throw new RuntimeException("Failed to retrieve inquiries.", e);
        }
    }

    @Transactional(readOnly = true)
    public Optional<Inquiry> getInquiryById(Long id) {
        try {
            return inquiryRepository.findById(id);
        } catch (DataAccessException e) {
            logger.error("Database error while retrieving inquiry ID: " + id, e);
            throw new RuntimeException("Failed to retrieve inquiry with ID: " + id, e);
        }
    }

    @Transactional(readOnly = true)
    public List<Inquiry> getInquiriesByProperty(Long propertyId) {
        try {
            return inquiryRepository.findByPropertyIdOrderByCreatedAtDesc(propertyId);
        } catch (DataAccessException e) {
            logger.error("Database error while retrieving inquiries for property ID: " + propertyId, e);
            throw new RuntimeException("Failed to retrieve inquiries for property.", e);
        }
    }

    public void deleteInquiry(Long id) {
        try {
            if (!inquiryRepository.existsById(id)) {
                throw new IllegalArgumentException("Inquiry not found with ID: " + id);
            }
            inquiryRepository.deleteById(id);
            logger.info("Deleted inquiry ID: " + id);
        } catch (IllegalArgumentException e) {
            logger.warn("Delete inquiry failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while deleting inquiry ID: " + id, e);
            throw new RuntimeException("Failed to delete inquiry due to a database error.", e);
        }
    }
}