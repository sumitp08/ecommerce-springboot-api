package com.ecommerce.project.controller;

import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.*;
import com.ecommerce.project.payload.SellerApplicationDTO;
import com.ecommerce.project.payload.SellerApplicationRequest;
import com.ecommerce.project.repositories.RoleRepository;
import com.ecommerce.project.repositories.SellerApplicationRepository;
import com.ecommerce.project.repositories.UserRepository;
import com.ecommerce.project.util.AuthUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SellerApplicationController {

    @Autowired
    private SellerApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AuthUtil authUtil;

    private SellerApplicationDTO toDTO(SellerApplication app) {
        return new SellerApplicationDTO(
                app.getId(),
                app.getUser().getUserId(),
                app.getUser().getUserName(),
                app.getUser().getEmail(),
                app.getStoreName(),
                app.getBusinessDescription(),
                app.getStatus(),
                app.getAdminNote(),
                app.getCreatedAt()
        );
    }

    // 1. User applies to become a seller
    @PostMapping("/seller-applications")
    public ResponseEntity<SellerApplicationDTO> apply(@Valid @RequestBody SellerApplicationRequest req) {
        User user = authUtil.loggedInUser();

        boolean alreadySeller = user.getRoles().stream()
                .anyMatch(r -> r.getRoleName() == AppRole.ROLE_SELLER);
        if (alreadySeller) {
            throw new APIException("You are already a seller.");
        }

        SellerApplication app = applicationRepository.findByUser(user).orElse(new SellerApplication());
        if (app.getId() != null && app.getStatus() == SellerApplicationStatus.PENDING) {
            throw new APIException("Your seller application is already pending review.");
        }

        app.setUser(user);
        app.setStoreName(req.getStoreName());
        app.setBusinessDescription(req.getBusinessDescription());
        app.setStatus(SellerApplicationStatus.PENDING);
        app.setAdminNote(null);
        app.setUpdatedAt(LocalDateTime.now());

        return new ResponseEntity<>(toDTO(applicationRepository.save(app)), HttpStatus.CREATED);
    }

    // 2. Logged-in user checks their own application status
    @GetMapping("/seller-applications/me")
    public ResponseEntity<SellerApplicationDTO> getMyApplication() {
        User user = authUtil.loggedInUser();
        return applicationRepository.findByUser(user)
                .map(app -> ResponseEntity.ok(toDTO(app)))
                .orElse(ResponseEntity.noContent().build());
    }

    // 3. Admin views all pending applications
    @GetMapping("/admin/seller-applications")
    public ResponseEntity<List<SellerApplicationDTO>> getApplications(
            @RequestParam(defaultValue = "PENDING") SellerApplicationStatus status) {
        List<SellerApplicationDTO> list = applicationRepository
                .findByStatusOrderByCreatedAtDesc(status)
                .stream()
                .map(this::toDTO)
                .toList();
        return ResponseEntity.ok(list);
    }

    // 4. Admin approves an application and grants ROLE_SELLER
    @Transactional
    @PutMapping("/admin/seller-applications/{id}/approve")
    public ResponseEntity<SellerApplicationDTO> approve(@PathVariable Long id) {
        SellerApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SellerApplication", "id", id));

        Role sellerRole = roleRepository.findByRoleName(AppRole.ROLE_SELLER)
                .orElseThrow(() -> new RuntimeException("ROLE_SELLER not found"));

        User user = app.getUser();
        user.getRoles().add(sellerRole);
        userRepository.save(user);

        app.setStatus(SellerApplicationStatus.APPROVED);
        app.setUpdatedAt(LocalDateTime.now());

        return ResponseEntity.ok(toDTO(applicationRepository.save(app)));
    }

    // 5. Admin rejects an application with an optional note
    @PutMapping("/admin/seller-applications/{id}/reject")
    public ResponseEntity<SellerApplicationDTO> reject(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        SellerApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SellerApplication", "id", id));

        app.setStatus(SellerApplicationStatus.REJECTED);
        app.setAdminNote(body != null ? body.get("adminNote") : null);
        app.setUpdatedAt(LocalDateTime.now());

        return ResponseEntity.ok(toDTO(applicationRepository.save(app)));
    }
}