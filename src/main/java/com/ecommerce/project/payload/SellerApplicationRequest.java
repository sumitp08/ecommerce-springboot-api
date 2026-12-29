package com.ecommerce.project.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SellerApplicationRequest {
    @NotBlank(message = "Store name is required")
    @Size(min = 3, max = 60)
    private String storeName;

    @Size(max = 500)
    private String businessDescription;
}