package com.example.PropertyRentalsMvc.repository;

import java.util.List;

import com.example.PropertyRentalsMvc.model.Inquiry;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    @Override
    @EntityGraph(attributePaths = {"property"})
    List<Inquiry> findAll();

    @EntityGraph(attributePaths = {"property"})
    List<Inquiry> findByPropertyIdOrderByCreatedAtDesc(Long propertyId);

    @EntityGraph(attributePaths = {"property"})
    List<Inquiry> findBySenderEmailIgnoreCaseOrderByCreatedAtDesc(String email);
}
