package com.ecommerce.project.repositories;

import com.ecommerce.project.model.SellerApplication;
import com.ecommerce.project.model.SellerApplicationStatus;
import com.ecommerce.project.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SellerApplicationRepository extends JpaRepository<SellerApplication, Long> {
    Optional<SellerApplication> findByUser(User user);
    List<SellerApplication> findByStatusOrderByCreatedAtDesc(SellerApplicationStatus status);
}