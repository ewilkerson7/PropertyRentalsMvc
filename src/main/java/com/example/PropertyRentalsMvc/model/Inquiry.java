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
import java.time.LocalDateTime;
import org.apache.log4j.Logger;

@Entity
@Table(name = "inquiries")
public class Inquiry {

    private static final Logger logger = Logger.getLogger(Inquiry.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @NotBlank(message = "Prospective tenant name is required")
    @Column(name = "sender_name", nullable = false, length = 100)
    private String senderName;

    @NotBlank(message = "Email is required")
    @Pattern(regexp = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$", message = "Invalid email format")
    @Column(name = "sender_email", nullable = false, length = 150)
    private String senderEmail;

    @Pattern(regexp = "^[0-9+()\\-\\s]{7,20}$", message = "Invalid phone number format")
    @Column(name = "sender_phone", length = 20)
    private String senderPhone;

    @NotBlank(message = "Message cannot be empty")
    @Column(nullable = false, length = 1000)
    private String message;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Inquiry() {
    }

    public Inquiry(Property property, String senderName, String senderEmail, String senderPhone, String message) {
        this.property = property;
        setSenderName(senderName);
        setSenderEmail(senderEmail);
        this.senderPhone = senderPhone;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Property getProperty() {
        return property;
    }

    public void setProperty(Property property) {
        this.property = property;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        if (StringUtils.isBlank(senderName)) {
            logger.warn("Attempted to create an inquiry with a blank sender name.");
        }
        this.senderName = senderName != null ? senderName.trim() : null;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        if (StringUtils.isBlank(senderEmail)) {
            logger.warn("Attempted to create an inquiry with a blank sender email.");
        }
        this.senderEmail = senderEmail != null ? senderEmail.trim() : null;
    }

    public String getSenderPhone() {
        return senderPhone;
    }

    public void setSenderPhone(String senderPhone) {
        this.senderPhone = senderPhone;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}