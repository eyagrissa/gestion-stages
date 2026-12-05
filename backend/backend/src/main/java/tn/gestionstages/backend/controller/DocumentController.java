package tn.gestionstages.backend.controller;

import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.service.DocumentService;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) { this.documentService = documentService; }

    @PostMapping("/upload/{category}")
    public Map<String, String> upload(@AuthenticationPrincipal AppUser user,
                                      @PathVariable String category,
                                      @RequestParam("file") MultipartFile file) {
        return Map.of("documentId", documentService.store(user, category, file));
    }

    @GetMapping("/download/{category}/{ownerId}/{filename}")
    public ResponseEntity<Resource> download(@AuthenticationPrincipal AppUser user,
                                             @PathVariable String category,
                                             @PathVariable Long ownerId,
                                             @PathVariable String filename) {
        Resource resource = documentService.load(user, category + "/" + ownerId + "/" + filename);
        String lower = filename.toLowerCase();
        MediaType mediaType = lower.endsWith(".pdf") ? MediaType.APPLICATION_PDF
                : lower.endsWith(".doc") ? MediaType.parseMediaType("application/msword")
                : lower.endsWith(".docx") ? MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                : lower.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        String ext = lower.contains(".") ? lower.substring(lower.lastIndexOf('.')) : "";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"document" + ext + "\"")
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.noStore())
                .contentType(mediaType)
                .body(resource);
    }
}
