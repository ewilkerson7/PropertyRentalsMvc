package com.example.PropertyRentalsMvc.model;

import io.micrometer.common.util.StringUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.apache.log4j.Logger;

@Entity
@Table(name = "photos")
public class Photo {

    private static final Logger logger = Logger.getLogger(Photo.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Photo URL or path is required")
    @Pattern(regexp = "^(https?://|/)[\\w\\-./%?&=]+$", message = "Invalid photo URL or file path")
    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(length = 150)
    private String caption;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    public Photo() {
    }

    public Photo(String imageUrl, String caption) {
        setImageUrl(imageUrl);
        this.caption = caption;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        if (StringUtils.isBlank(imageUrl)) {
            logger.warn("Attempted to set a blank image URL.");
        }
        this.imageUrl = imageUrl != null ? imageUrl.trim() : null;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public Property getProperty() {
        return property;
    }

    public void setProperty(Property property) {
        this.property = property;
    }
}