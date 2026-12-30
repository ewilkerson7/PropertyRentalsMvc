package com.example.PropertyRentalsMvc.repository;

import java.math.BigDecimal;
import java.util.List;

import com.example.PropertyRentalsMvc.model.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    List<Property> findByAddressContainingIgnoreCase(String addressKeyword);

    @Query("SELECT DISTINCT p FROM Property p LEFT JOIN p.features f WHERE "
            + "(:minRent IS NULL OR p.rentPerMonth >= :minRent) AND "
            + "(:maxRent IS NULL OR p.rentPerMonth <= :maxRent) AND "
            + "(:minBedrooms IS NULL OR p.bedrooms >= :minBedrooms) AND "
            + "(:minFullBaths IS NULL OR p.fullBaths >= :minFullBaths) AND "
            + "(:minSqFt IS NULL OR p.squareFootage >= :minSqFt) AND "
            + "(:featureName IS NULL OR LOWER(f.name) = LOWER(:featureName))")
    List<Property> searchProperties(
            @Param("minRent") BigDecimal minRent,
            @Param("maxRent") BigDecimal maxRent,
            @Param("minBedrooms") Integer minBedrooms,
            @Param("minFullBaths") Integer minFullBaths,
            @Param("minSqFt") Integer minSqFt,
            @Param("featureName") String featureName
    );
}