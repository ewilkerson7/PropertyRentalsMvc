package com.example.PropertyRentalsMvc.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.example.PropertyRentalsMvc.model.Feature;
import com.example.PropertyRentalsMvc.model.Photo;
import com.example.PropertyRentalsMvc.model.Property;
import com.example.PropertyRentalsMvc.repository.FeatureRepository;
import com.example.PropertyRentalsMvc.repository.PhotoRepository;
import com.example.PropertyRentalsMvc.repository.PropertyRepository;
import org.apache.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PropertyService {

    private static final Logger logger = Logger.getLogger(PropertyService.class);

    private final PropertyRepository propertyRepository;
    private final FeatureRepository featureRepository;
    private final PhotoRepository photoRepository;

    public PropertyService(PropertyRepository propertyRepository,
                           FeatureRepository featureRepository,
                           PhotoRepository photoRepository) {
        this.propertyRepository = propertyRepository;
        this.featureRepository = featureRepository;
        this.photoRepository = photoRepository;
    }

    public Property createProperty(Property property) {
        try {
            logger.info("Creating new property at address: " + property.getAddress());
            return propertyRepository.save(property);
        } catch (DataAccessException e) {
            logger.error("Database error while creating property at: " + property.getAddress(), e);
            throw new RuntimeException("Failed to create property due to a database error.", e);
        } catch (Exception e) {
            logger.error("Unexpected error while creating property.", e);
            throw new RuntimeException("An unexpected error occurred while creating the property.", e);
        }
    }

    @Transactional(readOnly = true)
    public List<Property> getAllProperties() {
        try {
            return propertyRepository.findAll();
        } catch (DataAccessException e) {
            logger.error("Database error while retrieving all properties.", e);
            throw new RuntimeException("Failed to retrieve properties.", e);
        }
    }

    @Transactional(readOnly = true)
    public Optional<Property> getPropertyById(Long id) {
        try {

            Optional<Property> opt = propertyRepository.findById(id);
            opt.ifPresent(p -> {
                p.getFeatures().size();
                p.getPhotos().size();
            });
            return opt;
        } catch (DataAccessException e) {
            logger.error("Database error while retrieving property ID: " + id, e);
            throw new RuntimeException("Failed to retrieve property with ID: " + id, e);
        }
    }

    @Transactional(readOnly = true)
    public List<Property> searchProperties(BigDecimal minRent, BigDecimal maxRent,
                                           Integer minBedrooms, Integer minFullBaths,
                                           Integer minSqFt, String featureName) {
        try {
            logger.info("Searching properties with filters - maxRent: " + maxRent
                    + ", minBedrooms: " + minBedrooms + ", feature: " + featureName);
            return propertyRepository.searchProperties(
                    minRent, maxRent, minBedrooms, minFullBaths, minSqFt, featureName);
        } catch (DataAccessException e) {
            logger.error("Database error while searching properties.", e);
            throw new RuntimeException("Failed to search properties.", e);
        }
    }

    public Property updateProperty(Long id, Property updatedData) {
        try {
            Property existing = propertyRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Property not found with ID: " + id));

            existing.setAddress(updatedData.getAddress());
            existing.setSquareFootage(updatedData.getSquareFootage());
            existing.setBedrooms(updatedData.getBedrooms());
            existing.setFullBaths(updatedData.getFullBaths());
            existing.setHalfBaths(updatedData.getHalfBaths());
            existing.setRentPerMonth(updatedData.getRentPerMonth());

            logger.info("Updated property ID: " + id);
            return propertyRepository.save(existing);
        } catch (IllegalArgumentException e) {
            logger.warn("Update failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while updating property ID: " + id, e);
            throw new RuntimeException("Failed to update property due to a database error.", e);
        }
    }

    public void deleteProperty(Long id) {
        try {
            if (!propertyRepository.existsById(id)) {
                throw new IllegalArgumentException("Property not found with ID: " + id);
            }
            propertyRepository.deleteById(id);
            logger.info("Deleted property ID: " + id);
        } catch (IllegalArgumentException e) {
            logger.warn("Delete failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while deleting property ID: " + id, e);
            throw new RuntimeException("Failed to delete property due to a database error.", e);
        }
    }

    public Property addFeatureToProperty(Long propertyId, Long featureId) {
        try {
            Property property = propertyRepository.findById(propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Property not found with ID: " + propertyId));
            Feature feature = featureRepository.findById(featureId)
                    .orElseThrow(() -> new IllegalArgumentException("Feature not found with ID: " + featureId));

            property.addFeature(feature);
            return propertyRepository.save(property);
        } catch (IllegalArgumentException e) {
            logger.warn("Add feature failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while adding feature ID " + featureId + " to property ID " + propertyId, e);
            throw new RuntimeException("Failed to add feature to property.", e);
        }
    }

    public Property removeFeatureFromProperty(Long propertyId, Long featureId) {
        try {
            Property property = propertyRepository.findById(propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Property not found with ID: " + propertyId));
            Feature feature = featureRepository.findById(featureId)
                    .orElseThrow(() -> new IllegalArgumentException("Feature not found with ID: " + featureId));

            property.removeFeature(feature);
            return propertyRepository.save(property);
        } catch (IllegalArgumentException e) {
            logger.warn("Remove feature failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while removing feature ID " + featureId + " from property ID " + propertyId, e);
            throw new RuntimeException("Failed to remove feature from property.", e);
        }
    }

    public Photo addPhotoToProperty(Long propertyId, Photo photo) {
        try {
            Property property = propertyRepository.findById(propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Property not found with ID: " + propertyId));
            property.addPhoto(photo);
            return photoRepository.save(photo);
        } catch (IllegalArgumentException e) {
            logger.warn("Add photo failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while adding photo to property ID: " + propertyId, e);
            throw new RuntimeException("Failed to add photo to property.", e);
        }
    }

    public void deletePhoto(Long photoId) {
        try {
            if (!photoRepository.existsById(photoId)) {
                throw new IllegalArgumentException("Photo not found with ID: " + photoId);
            }
            photoRepository.deleteById(photoId);
            logger.info("Deleted photo ID: " + photoId);
        } catch (IllegalArgumentException e) {
            logger.warn("Delete photo failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while deleting photo ID: " + photoId, e);
            throw new RuntimeException("Failed to delete photo.", e);
        }
    }
}