package com.ecommerce.project.payload;

import com.ecommerce.project.model.SellerApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SellerApplicationDTO {
    private Long id;
    private Long userId;
    private String username;
    private String email;
    private String storeName;
    private String businessDescription;
    private SellerApplicationStatus status;
    private String adminNote;
    private LocalDateTime createdAt;
}