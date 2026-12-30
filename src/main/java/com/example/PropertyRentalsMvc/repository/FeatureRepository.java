package com.example.PropertyRentalsMvc.repository;

import java.util.Optional;

import com.example.PropertyRentalsMvc.model.Feature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeatureRepository extends JpaRepository<Feature, Long> {

    Optional<Feature> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}