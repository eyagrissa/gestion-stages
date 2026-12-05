package tn.gestionstages.backend.service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.enums.Role;
import tn.gestionstages.backend.repository.InternshipApplicationRepository;

@Service
public class DocumentService {

    private final InternshipApplicationRepository applicationRepository;

    @Value("${app.files.storage-dir:./uploads}")
    private String storageDir;

    @Value("${app.files.max-size:10485760}")
    private long maxSize;

    private static final Set<String> CATEGORIES =
            Set.of("cv", "motivation", "logo", "photo", "stage", "soutenance");

    private static final String UUID_PATTERN =
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}";

    public DocumentService(InternshipApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public String store(AppUser user, String category, MultipartFile file) {
        if (user == null || user.getId() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        String normalizedCategory = normalizeCategory(category);
        validateUploadPermission(user, normalizedCategory);

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Fichier vide");
        }

        if (file.getSize() > maxSize) {
            throw new ResponseStatusException(
                    HttpStatus.CONTENT_TOO_LARGE, "Fichier trop volumineux");
        }

        String mime = file.getContentType();
        String ext = getExtension(file.getOriginalFilename());

        boolean pdf = "application/pdf".equalsIgnoreCase(mime)
                && ".pdf".equals(ext);

        boolean doc = ("application/msword".equalsIgnoreCase(mime)
                || "application/octet-stream".equalsIgnoreCase(mime))
                && ".doc".equals(ext);

        boolean docx = ("application/vnd.openxmlformats-officedocument.wordprocessingml.document".equalsIgnoreCase(mime)
                || "application/zip".equalsIgnoreCase(mime)
                || "application/octet-stream".equalsIgnoreCase(mime))
                && ".docx".equals(ext);

        boolean document = pdf || doc || docx;

        boolean image = ("image/jpeg".equalsIgnoreCase(mime)
                || "image/png".equalsIgnoreCase(mime))
                && Set.of(".jpg", ".jpeg", ".png").contains(ext);

        boolean docOnly = Set.of("cv", "motivation", "stage", "soutenance").contains(normalizedCategory);

        if (!(document || image) || (docOnly && !document)) {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Format non autorisé. Utilisez PDF ou Word (.doc, .docx).");
        }

        if (pdf && !hasPdfSignature(file)) {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Signature PDF invalide");
        }
        if (doc && !hasDocSignature(file)) {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Signature Word (.doc) invalide");
        }
        if (docx && !hasDocxSignature(file)) {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Signature Word (.docx) invalide");
        }

        try {
            Path root = getStorageRoot();

            Path destination = root.resolve(normalizedCategory)
                    .resolve(String.valueOf(user.getId()))
                    .normalize();

            if (!destination.startsWith(root)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Chemin invalide");
            }

            Files.createDirectories(destination);

            String storedName = UUID.randomUUID() + ext;

            Path target = destination.resolve(storedName).normalize();

            if (!target.startsWith(destination)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Chemin invalide");
            }

            try (InputStream input = file.getInputStream()) {
                Files.copy(input, target);
            }

            return normalizedCategory + "/" + user.getId() + "/" + storedName;

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Impossible d'enregistrer le fichier");
        }
    }

    public Resource load(AppUser user, String relativePath) {
        if (user == null || user.getId() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        String normalized = normalizeRelativePath(relativePath);
        String[] parts = normalized.split("/", -1);

        if (parts.length != 3) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Identifiant de fichier invalide");
        }

        String category = normalizeCategory(parts[0]);
        String ownerPart = parts[1];
        String filename = parts[2];

        Long ownerId;

        try {
            ownerId = Long.parseLong(ownerPart);
            if (ownerId <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Identifiant de fichier invalide");
        }

        validateFilename(category, filename);

        boolean admin = user.getRole() == Role.ADMIN
                || user.getRole() == Role.DEPARTMENT_HEAD
                || user.getRole() == Role.SECRETARY
                || user.getRole() == Role.DIRECTOR
                || user.getRole() == Role.SUPERVISOR;
        boolean ownFile = ownerId.equals(user.getId());

        boolean companyAuthorized =
                user.getRole() == Role.COMPANY
                && category.equals("cv")
                && applicationRepository.existsByCvUrlAndOfferCompanyUserId(
                        normalized, user.getId());

        if (!admin && !ownFile && !companyAuthorized) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Accès au document refusé");
        }

        try {
            Path root = getStorageRoot();
            Path file = root.resolve(normalized).normalize();

            if (!file.startsWith(root) || !Files.isRegularFile(file)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Document introuvable");
            }

            return new UrlResource(file.toUri());

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Document introuvable");
        }
    }

    public void validateStudentCv(Long userId, String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return;
        }

        String normalized = normalizeRelativePath(relativePath);
        String[] parts = normalized.split("/", -1);

        if (userId == null
                || parts.length != 3
                || !"cv".equals(parts[0])
                || !String.valueOf(userId).equals(parts[1])
                || !parts[2].matches(UUID_PATTERN + "\\.(pdf|doc|docx)")) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "CV invalide ou non autorisé");
        }

        try {
            Path root = getStorageRoot();
            Path file = root.resolve(normalized).normalize();

            if (!file.startsWith(root) || !Files.isRegularFile(file)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "CV introuvable");
            }

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "CV introuvable");
        }
    }

    private void validateUploadPermission(AppUser user, String category) {
        Role role = user.getRole();

        boolean allowed = switch (category) {
            case "cv", "motivation" -> role == Role.STUDENT;
            case "logo" -> role == Role.COMPANY;
            case "photo" -> role == Role.STUDENT
                    || role == Role.COMPANY
                    || role == Role.ADMIN;
            case "stage", "soutenance" -> role == Role.STUDENT
                    || role == Role.COMPANY
                    || role == Role.ADMIN
                    || role == Role.DEPARTMENT_HEAD
                    || role == Role.SECRETARY
                    || role == Role.DIRECTOR
                    || role == Role.SUPERVISOR;
            default -> false;
        };

        if (!allowed) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Vous n'êtes pas autorisé à téléverser cette catégorie");
        }
    }

    private void validateFilename(String category, String filename) {
        String extension;

        if (filename.matches(UUID_PATTERN + "\\.(pdf|doc|docx)")) {
            extension = filename.substring(filename.lastIndexOf('.'));
        } else if (filename.matches(UUID_PATTERN + "\\.jpg")
                || filename.matches(UUID_PATTERN + "\\.jpeg")
                || filename.matches(UUID_PATTERN + "\\.png")) {
            extension = filename.substring(filename.lastIndexOf('.'));
        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Nom de fichier invalide");
        }

        if (Set.of("cv", "motivation", "stage", "soutenance").contains(category)
                && !Set.of(".pdf", ".doc", ".docx").contains(extension)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Format de fichier invalide");
        }
    }

    private String normalizeCategory(String category) {
        if (category == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Catégorie manquante");
        }

        String value = category.toLowerCase(Locale.ROOT);

        if (!CATEGORIES.contains(value)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Catégorie de document invalide");
        }

        return value;
    }

    private String normalizeRelativePath(String path) {
        if (path == null
                || path.isBlank()
                || path.startsWith("/")
                || path.contains("..")
                || path.contains("\\")
                || path.contains("%")
                || path.contains("\0")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Chemin invalide");
        }

        return path;
    }

    private Path getStorageRoot() {
        return Path.of(storageDir).toAbsolutePath().normalize();
    }

    private String getExtension(String filename) {
        if (filename == null) return "";

        int dot = filename.lastIndexOf('.');
        if (dot < 0) return "";

        return filename.substring(dot).toLowerCase(Locale.ROOT);
    }

    private boolean hasPdfSignature(MultipartFile file) {
        try (InputStream input = file.getInputStream()) {
            byte[] header = new byte[5];
            return input.read(header) == 5
                    && new String(header, java.nio.charset.StandardCharsets.US_ASCII)
                            .equals("%PDF-");
        } catch (Exception e) {
            return false;
        }
    }

    private boolean hasDocSignature(MultipartFile file) {
        try (InputStream input = file.getInputStream()) {
            byte[] h = new byte[4];
            return input.read(h) == 4
                    && (h[0] & 0xFF) == 0xD0
                    && (h[1] & 0xFF) == 0xCF
                    && (h[2] & 0xFF) == 0x11
                    && (h[3] & 0xFF) == 0xE0;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean hasDocxSignature(MultipartFile file) {
        try (InputStream input = file.getInputStream()) {
            byte[] h = new byte[4];
            return input.read(h) == 4
                    && h[0] == 'P' && h[1] == 'K' && h[2] == 0x03 && h[3] == 0x04;
        } catch (Exception e) {
            return false;
        }
    }
}
