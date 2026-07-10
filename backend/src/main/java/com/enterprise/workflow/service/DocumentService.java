package com.enterprise.workflow.service;

import com.enterprise.workflow.dto.DocumentResponse;
import com.enterprise.workflow.dto.ReviewRequest;
import com.enterprise.workflow.model.User;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface DocumentService {
    DocumentResponse uploadDocument(MultipartFile file, User employee) throws IOException;
    List<DocumentResponse> listDocuments(User user);
    DocumentResponse getDocumentDetails(Long id, User user);
    DocumentResponse assignReviewer(Long docId, Long reviewerId, User admin);
    DocumentResponse startReview(Long docId, User reviewer);
    DocumentResponse performReviewAction(Long docId, ReviewRequest request, User reviewer);
    String getDocumentFilePath(Long id, User user);
}
