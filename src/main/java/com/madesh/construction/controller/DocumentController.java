package com.madesh.construction.controller;

import com.madesh.construction.exception.ResourceNotFoundException;
import com.madesh.construction.model.ConstructionProject;
import com.madesh.construction.model.ProjectDocument;
import com.madesh.construction.repository.DocumentRepository;
import com.madesh.construction.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*")
public class DocumentController {
    private final DocumentRepository documentRepository;
    private final ProjectRepository projectRepository;
    private final Path uploadPath;

    public DocumentController(DocumentRepository documentRepository, ProjectRepository projectRepository,
                              @Value("${app.upload-dir:uploads}") String uploadDir) throws IOException {
        this.documentRepository = documentRepository;
        this.projectRepository = projectRepository;
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);
    }

    @GetMapping("/project/{projectId}")
    public List<ProjectDocument> getByProject(@PathVariable Long projectId) {
        return documentRepository.findByProjectIdOrderByUploadedAtDesc(projectId);
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectDocument upload(@RequestParam Long projectId, @RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new IllegalArgumentException("Please select a file.");
        if (file.getSize() > 10 * 1024 * 1024) throw new IllegalArgumentException("File size must be 10 MB or less.");
        ConstructionProject project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        String originalName = Path.of(file.getOriginalFilename() == null ? "document" : file.getOriginalFilename()).getFileName().toString();
        String storedName = UUID.randomUUID() + "_" + originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path destination = uploadPath.resolve(storedName).normalize();
        if (!destination.startsWith(uploadPath)) throw new IllegalArgumentException("Invalid file name.");
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        ProjectDocument document = new ProjectDocument();
        document.setOriginalFileName(originalName);
        document.setStoredFileName(storedName);
        document.setContentType(file.getContentType());
        document.setUploadedAt(LocalDateTime.now());
        document.setProject(project);
        return documentRepository.save(document);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) throws MalformedURLException {
        ProjectDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
        Path path = uploadPath.resolve(document.getStoredFileName()).normalize();
        Resource resource = new UrlResource(path.toUri());
        if (!resource.exists() || !resource.isReadable()) throw new ResourceNotFoundException("File is no longer available.");
        String contentType = document.getContentType() == null ? "application/octet-stream" : document.getContentType();
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(document.getOriginalFileName()).build().toString())
                .body(resource);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws IOException {
        ProjectDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
        Files.deleteIfExists(uploadPath.resolve(document.getStoredFileName()).normalize());
        documentRepository.delete(document);
    }
}
