package com.example.PropertyRentalsMvc.model;

import io.micrometer.common.util.StringUtils;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.apache.log4j.Logger;

@Entity
@Table(name = "properties")
public class Property {

    private static final Logger logger = Logger.getLogger(Property.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Address is required")
    @Pattern(regexp = "^[a-zA-Z0-9\\s.,#-]+$", message = "Address contains invalid characters")
    @Column(nullable = false, length = 255)
    private String address;

    @Positive(message = "Square footage must be greater than zero")
    @Column(name = "square_footage", nullable = false)
    private Integer squareFootage;

    @Min(value = 0, message = "Number of bedrooms cannot be negative")
    @Column(nullable = false)
    private Integer bedrooms;

    @Min(value = 0, message = "Number of full baths cannot be negative")
    @Column(name = "full_baths", nullable = false)
    private Integer fullBaths;

    @Min(value = 0, message = "Number of half baths cannot be negative")
    @Column(name = "half_baths", nullable = false)
    private Integer halfBaths;

    @Positive(message = "Rent per month must be greater than zero")
    @Column(name = "rent_per_month", nullable = false, precision = 10, scale = 2)
    private BigDecimal rentPerMonth;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Photo> photos = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "property_features",
            joinColumns = @JoinColumn(name = "property_id"),
            inverseJoinColumns = @JoinColumn(name = "feature_id")
    )
    private Set<Feature> features = new HashSet<>();

    public Property() {
    }

    public Property(String address, Integer squareFootage, Integer bedrooms,
                    Integer fullBaths, Integer halfBaths, BigDecimal rentPerMonth) {
        setAddress(address);
        this.squareFootage = squareFootage;
        this.bedrooms = bedrooms;
        this.fullBaths = fullBaths;
        this.halfBaths = halfBaths;
        this.rentPerMonth = rentPerMonth;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (StringUtils.isBlank(address)) {
            logger.warn("Attempted to set a blank property address.");
        }
        this.address = address != null ? address.trim() : null;
    }

    public Integer getSquareFootage() {
        return squareFootage;
    }

    public void setSquareFootage(Integer squareFootage) {
        this.squareFootage = squareFootage;
    }

    public Integer getBedrooms() {
        return bedrooms;
    }

    public void setBedrooms(Integer bedrooms) {
        this.bedrooms = bedrooms;
    }

    public Integer getFullBaths() {
        return fullBaths;
    }

    public void setFullBaths(Integer fullBaths) {
        this.fullBaths = fullBaths;
    }

    public Integer getHalfBaths() {
        return halfBaths;
    }

    public void setHalfBaths(Integer halfBaths) {
        this.halfBaths = halfBaths;
    }

    public BigDecimal getRentPerMonth() {
        return rentPerMonth;
    }

    public void setRentPerMonth(BigDecimal rentPerMonth) {
        this.rentPerMonth = rentPerMonth;
    }

    public List<Photo> getPhotos() {
        return photos;
    }

    public void setPhotos(List<Photo> photos) {
        this.photos = photos;
    }

    public void addPhoto(Photo photo) {
        if (photo != null) {
            photos.add(photo);
            photo.setProperty(this);
            logger.info("Added photo to property ID: " + this.id);
        }
    }

    public void removePhoto(Photo photo) {
        if (photo != null) {
            photos.remove(photo);
            photo.setProperty(null);
        }
    }

    public Set<Feature> getFeatures() {
        return features;
    }

    public void setFeatures(Set<Feature> features) {
        this.features = features;
    }

    public void addFeature(Feature feature) {
        if (feature != null) {
            features.add(feature);
            logger.info("Added feature '" + feature.getName() + "' to property ID: " + this.id);
        }
    }

    public void removeFeature(Feature feature) {
        if (feature != null) {
            features.remove(feature);
        }
    }
}
