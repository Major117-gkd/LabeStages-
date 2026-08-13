package com.labe.stages.controller;

import com.labe.stages.entity.StatutTache;
import com.labe.stages.entity.Tache;
import com.labe.stages.service.TacheService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class TacheController {

    @Autowired
    private TacheService tacheService;

    @GetMapping("/themes/{themeId}/taches")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENCADREUR', 'ETUDIANT')")
    public ResponseEntity<List<Tache>> getTachesByTheme(@PathVariable Long themeId) {
        return ResponseEntity.ok(tacheService.getTachesByTheme(themeId));
    }

    @PostMapping("/themes/{themeId}/taches")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENCADREUR', 'ETUDIANT')")
    public ResponseEntity<Tache> createTache(@PathVariable Long themeId, @Valid @RequestBody Tache tache) {
        Tache created = tacheService.create(themeId, tache);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/taches/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENCADREUR', 'ETUDIANT')")
    public ResponseEntity<Tache> updateTache(@PathVariable Long id, @Valid @RequestBody Tache tache) {
        return ResponseEntity.ok(tacheService.update(id, tache));
    }

    @PatchMapping("/taches/{id}/statut")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENCADREUR', 'ETUDIANT')")
    public ResponseEntity<Tache> updateStatut(@PathVariable Long id, @RequestBody Map<String, String> body) {
        StatutTache statut = StatutTache.valueOf(body.get("statut"));
        return ResponseEntity.ok(tacheService.updateStatut(id, statut));
    }

    @DeleteMapping("/taches/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENCADREUR', 'ETUDIANT')")
    public ResponseEntity<Void> deleteTache(@PathVariable Long id) {
        tacheService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
