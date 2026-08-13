package com.labe.stages.service;

import com.labe.stages.entity.Etudiant;
import com.labe.stages.exception.BusinessException;
import com.labe.stages.exception.ResourceNotFoundException;
import com.labe.stages.repository.EtudiantRepository;
import com.labe.stages.repository.ThemeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class EtudiantService {

    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private ThemeRepository themeRepository;
    @Autowired
    private com.labe.stages.repository.UserRepository userRepository;
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public List<Etudiant> findAll() {
        return etudiantRepository.findAll();
    }

    public Etudiant findById(Long id) {
        return etudiantRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable avec l'id : " + id));
    }

    public List<Etudiant> search(String q) {
        if (q == null || q.isBlank()) {
            return findAll();
        }
        return etudiantRepository
                .findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrMatriculeContainingIgnoreCase(q, q, q);
    }

    @Transactional
    public Etudiant create(Etudiant etudiant) {
        if (etudiantRepository.existsByMatricule(etudiant.getMatricule())) {
            throw new BusinessException("Le matricule '" + etudiant.getMatricule() + "' est déjà utilisé");
        }
        if (etudiantRepository.existsByEmail(etudiant.getEmail())) {
            throw new BusinessException("L'e-mail '" + etudiant.getEmail() + "' est déjà utilisé");
        }
        etudiant.setId(null);
        Etudiant saved = etudiantRepository.save(etudiant);

        // Création automatique du compte utilisateur
        if (!userRepository.existsByEmail(saved.getEmail())) {
            com.labe.stages.entity.User user = new com.labe.stages.entity.User();
            user.setEmail(saved.getEmail());
            user.setPassword(passwordEncoder.encode("Labe2026!"));
            user.setRole(com.labe.stages.entity.Role.ETUDIANT);
            userRepository.save(user);
        }

        return saved;
    }

    @Transactional
    public Etudiant update(Long id, Etudiant payload) {
        Etudiant existant = findById(id);

        if (!existant.getMatricule().equalsIgnoreCase(payload.getMatricule())
                && etudiantRepository.existsByMatricule(payload.getMatricule())) {
            throw new BusinessException("Le matricule '" + payload.getMatricule() + "' est déjà utilisé");
        }
        if (!existant.getEmail().equalsIgnoreCase(payload.getEmail())
                && etudiantRepository.existsByEmail(payload.getEmail())) {
            throw new BusinessException("L'e-mail '" + payload.getEmail() + "' est déjà utilisé");
        }

        // Si l'e-mail a changé, on met à jour le User correspondant (si existant)
        if (!existant.getEmail().equalsIgnoreCase(payload.getEmail())) {
            userRepository.findByEmail(existant.getEmail()).ifPresent(user -> {
                user.setEmail(payload.getEmail());
                userRepository.save(user);
            });
        }

        existant.setMatricule(payload.getMatricule());
        existant.setNom(payload.getNom());
        existant.setPrenom(payload.getPrenom());
        existant.setEmail(payload.getEmail());
        existant.setNiveau(payload.getNiveau());
        return etudiantRepository.save(existant);
    }

    @Autowired
    private ThemeService themeService;

    @Transactional
    @SuppressWarnings("null")
    public void delete(Long id) {
        Etudiant existant = findById(id);
        
        // Suppression en cascade des thèmes liés
        List<com.labe.stages.entity.Theme> themes = themeRepository.findByEtudiantId(id);
        for (com.labe.stages.entity.Theme t : themes) {
            themeService.delete(t.getId());
        }
        
        // Suppression du compte de connexion
        userRepository.findByEmail(existant.getEmail()).ifPresent(user -> userRepository.delete(user));
        
        etudiantRepository.delete(Objects.requireNonNull(existant));
    }
}
