package com.labe.stages.controller;

import com.labe.stages.entity.Encadreur;
import com.labe.stages.service.EncadreurService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/encadreurs")
@CrossOrigin(origins = "*")
public class EncadreurController {

    @Autowired
    private EncadreurService encadreurService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ETUDIANT', 'ENCADREUR')")
    public ResponseEntity<List<Encadreur>> getAll() {
        return ResponseEntity.ok(encadreurService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ETUDIANT', 'ENCADREUR')")
    public ResponseEntity<Encadreur> getById(@PathVariable Long id) {
        return ResponseEntity.ok(encadreurService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Encadreur> create(@Valid @RequestBody Encadreur encadreur) {
        Encadreur created = encadreurService.create(encadreur);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Encadreur> update(@PathVariable Long id, @Valid @RequestBody Encadreur encadreur) {
        return ResponseEntity.ok(encadreurService.update(id, encadreur));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        encadreurService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
