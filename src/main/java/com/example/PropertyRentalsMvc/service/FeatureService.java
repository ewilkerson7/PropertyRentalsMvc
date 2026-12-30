package com.example.PropertyRentalsMvc.service;

import java.util.List;
import java.util.Optional;

import com.example.PropertyRentalsMvc.model.Feature;
import com.example.PropertyRentalsMvc.repository.FeatureRepository;
import org.apache.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FeatureService {

    private static final Logger logger = Logger.getLogger(FeatureService.class);

    private final FeatureRepository featureRepository;

    public FeatureService(FeatureRepository featureRepository) {
        this.featureRepository = featureRepository;
    }

    public Feature createFeature(Feature feature) {
        try {
            if (featureRepository.existsByNameIgnoreCase(feature.getName())) {
                throw new IllegalArgumentException("Feature already exists: " + feature.getName());
            }
            logger.info("Creating new feature: " + feature.getName());
            return featureRepository.save(feature);
        } catch (IllegalArgumentException e) {
            logger.warn("Create feature failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while creating feature: " + feature.getName(), e);
            throw new RuntimeException("Failed to create feature due to a database error.", e);
        }
    }

    @Transactional(readOnly = true)
    public List<Feature> getAllFeatures() {
        try {
            return featureRepository.findAll();
        } catch (DataAccessException e) {
            logger.error("Database error while retrieving all features.", e);
            throw new RuntimeException("Failed to retrieve features.", e);
        }
    }

    @Transactional(readOnly = true)
    public Optional<Feature> getFeatureById(Long id) {
        try {
            return featureRepository.findById(id);
        } catch (DataAccessException e) {
            logger.error("Database error while retrieving feature ID: " + id, e);
            throw new RuntimeException("Failed to retrieve feature with ID: " + id, e);
        }
    }

    public Feature updateFeature(Long id, Feature updatedData) {
        try {
            Feature existing = featureRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Feature not found with ID: " + id));

            existing.setName(updatedData.getName());
            existing.setDescription(updatedData.getDescription());
            logger.info("Updated feature ID: " + id);
            return featureRepository.save(existing);
        } catch (IllegalArgumentException e) {
            logger.warn("Update feature failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while updating feature ID: " + id, e);
            throw new RuntimeException("Failed to update feature due to a database error.", e);
        }
    }

    public void deleteFeature(Long id) {
        try {
            if (!featureRepository.existsById(id)) {
                throw new IllegalArgumentException("Feature not found with ID: " + id);
            }
            featureRepository.deleteById(id);
            logger.info("Deleted feature ID: " + id);
        } catch (IllegalArgumentException e) {
            logger.warn("Delete feature failed: " + e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            logger.error("Database error while deleting feature ID: " + id, e);
            throw new RuntimeException("Failed to delete feature due to a database error.", e);
        }
    }
}