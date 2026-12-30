package com.example.PropertyRentalsMvc.repository;

import java.util.List;

import com.example.PropertyRentalsMvc.model.Photo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PhotoRepository extends JpaRepository<Photo, Long> {

    List<Photo> findByPropertyId(Long propertyId);
}