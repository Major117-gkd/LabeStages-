package com.labe.stages.controller;

import com.labe.stages.entity.StatutTheme;
import com.labe.stages.entity.Theme;
import com.labe.stages.service.ThemeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/themes")
@CrossOrigin(origins = "*")
public class ThemeController {

    @Autowired
    private ThemeService themeService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ENCADREUR', 'ETUDIANT')")
    public ResponseEntity<List<Theme>> getAll(
            @RequestParam(required = false) StatutTheme statut,
            @RequestParam(required = false) String domaine,
            @RequestParam(required = false) String q) {
        if (statut != null || (domaine != null && !domaine.isBlank()) || (q != null && !q.isBlank())) {
            return ResponseEntity.ok(themeService.search(statut, domaine, q));
        }
        return ResponseEntity.ok(themeService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENCADREUR', 'ETUDIANT')")
    public ResponseEntity<Theme> getById(@PathVariable Long id) {
        return ResponseEntity.ok(themeService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ENCADREUR', 'ETUDIANT')")
    public ResponseEntity<Theme> create(@Valid @RequestBody Theme theme) {
        Theme created = themeService.create(theme);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENCADREUR', 'ETUDIANT')")
    public ResponseEntity<Theme> update(@PathVariable Long id, @Valid @RequestBody Theme theme) {
        return ResponseEntity.ok(themeService.update(id, theme));
    }

    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENCADREUR')")
    public ResponseEntity<Theme> changerStatut(@PathVariable Long id, @RequestBody Map<String, String> body) {
        StatutTheme statut = StatutTheme.valueOf(body.get("statut"));
        return ResponseEntity.ok(themeService.changerStatut(id, statut));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        themeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Autowired
    private com.labe.stages.service.FileStorageService fileStorageService;
    @Autowired
    private com.labe.stages.repository.ThemeRepository themeRepository;

    @PostMapping("/{id}/rapport")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENCADREUR', 'ETUDIANT')")
    public ResponseEntity<Theme> uploadRapport(@PathVariable Long id, @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        Theme theme = themeService.findById(id);
        String fileName = fileStorageService.storeFile(file);
        theme.setRapportPath(fileName);
        Theme saved = themeRepository.save(theme);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}/rapport/download")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENCADREUR', 'ETUDIANT')")
    public ResponseEntity<org.springframework.core.io.Resource> downloadRapport(@PathVariable Long id, jakarta.servlet.http.HttpServletRequest request) {
        Theme theme = themeService.findById(id);
        if (theme.getRapportPath() == null || theme.getRapportPath().isEmpty()) {
            throw new com.labe.stages.exception.ResourceNotFoundException("Aucun rapport associé à ce thème.");
        }
        
        org.springframework.core.io.Resource resource = fileStorageService.loadFileAsResource(theme.getRapportPath());
        
        String contentType = "application/pdf";
        return ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.parseMediaType(contentType))
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
