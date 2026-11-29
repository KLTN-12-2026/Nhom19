package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.UploadedImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UploadedImageRepository extends JpaRepository<UploadedImage, String> { }
