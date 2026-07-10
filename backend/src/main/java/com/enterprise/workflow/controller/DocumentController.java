package com.enterprise.workflow.controller;

import com.enterprise.workflow.dto.DocumentResponse;
import com.enterprise.workflow.dto.ReviewRequest;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.service.DocumentService;
import com.enterprise.workflow.service.UserService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final UserService userService;

    public DocumentController(DocumentService documentService, UserService userService) {
        this.documentService = documentService;
        this.userService = userService;
    }

    @PostMapping("/upload")
    public ResponseEntity<DocumentResponse> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        try {
            User user = userService.findByEmail(userDetails.getUsername());
            DocumentResponse resp = documentService.uploadDocument(file, user);
            return ResponseEntity.ok(resp);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping
    public ResponseEntity<List<DocumentResponse>> listDocuments(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User user = userService.findByEmail(userDetails.getUsername());
        return ResponseEntity.ok(documentService.listDocuments(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getDocumentDetails(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User user = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(documentService.getDocumentDetails(id, user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<DocumentResponse> assignReviewer(
            @PathVariable Long id,
            @RequestParam Long reviewerId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User admin = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(documentService.assignReviewer(id, reviewerId, admin));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/{id}/start-review")
    public ResponseEntity<DocumentResponse> startReview(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User reviewer = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(documentService.startReview(id, reviewer));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/{id}/action")
    public ResponseEntity<DocumentResponse> performReviewAction(
            @PathVariable Long id,
            @RequestBody ReviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User reviewer = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(documentService.performReviewAction(id, request, reviewer));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        try {
            User user = userService.findByEmail(userDetails.getUsername());
            String filePath = documentService.getDocumentFilePath(id, user);

            if (filePath.startsWith("http://") || filePath.startsWith("https://")) {
                return ResponseEntity.status(org.springframework.http.HttpStatus.FOUND)
                        .location(java.net.URI.create(filePath))
                        .build();
            }

            Path path = Paths.get(filePath);
            Resource resource = new UrlResource(path.toUri());

            if (resource.exists() || resource.isReadable()) {
                String contentType = Files.probeContentType(path);
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}
