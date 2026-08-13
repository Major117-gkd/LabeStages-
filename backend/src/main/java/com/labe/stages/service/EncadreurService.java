package com.labe.stages.service;

import com.labe.stages.entity.Encadreur;
import com.labe.stages.exception.BusinessException;
import com.labe.stages.exception.ResourceNotFoundException;
import com.labe.stages.repository.EncadreurRepository;
import com.labe.stages.repository.ThemeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class EncadreurService {

    @Autowired
    private EncadreurRepository encadreurRepository;
    @Autowired
    private ThemeRepository themeRepository;
    @Autowired
    private com.labe.stages.repository.UserRepository userRepository;
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public List<Encadreur> findAll() {
        return encadreurRepository.findAll();
    }

    public Encadreur findById(Long id) {
        return encadreurRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Encadreur introuvable avec l'id : " + id));
    }

    @Transactional
    public Encadreur create(Encadreur encadreur) {
        if (encadreurRepository.existsByEmail(encadreur.getEmail())) {
            throw new BusinessException("L'e-mail '" + encadreur.getEmail() + "' est déjà utilisé");
        }
        encadreur.setId(null);
        Encadreur saved = encadreurRepository.save(encadreur);

        // Création automatique du compte utilisateur
        if (!userRepository.existsByEmail(saved.getEmail())) {
            com.labe.stages.entity.User user = new com.labe.stages.entity.User();
            user.setEmail(saved.getEmail());
            user.setPassword(passwordEncoder.encode("Labe2026!"));
            user.setRole(com.labe.stages.entity.Role.ENCADREUR);
            userRepository.save(user);
        }

        return saved;
    }

    @Transactional
    public Encadreur update(Long id, Encadreur payload) {
        Encadreur existant = findById(id);

        if (!existant.getEmail().equalsIgnoreCase(payload.getEmail())
                && encadreurRepository.existsByEmail(payload.getEmail())) {
            throw new BusinessException("L'e-mail '" + payload.getEmail() + "' est déjà utilisé");
        }

        // Si l'e-mail a changé, on met à jour le User correspondant
        if (!existant.getEmail().equalsIgnoreCase(payload.getEmail())) {
            userRepository.findByEmail(existant.getEmail()).ifPresent(user -> {
                user.setEmail(payload.getEmail());
                userRepository.save(user);
            });
        }

        existant.setNom(payload.getNom());
        existant.setEmail(payload.getEmail());
        existant.setSpecialite(payload.getSpecialite());
        existant.setDisponibilite(payload.getDisponibilite());
        return encadreurRepository.save(existant);
    }

    @Autowired
    private ThemeService themeService;

    @Transactional
    @SuppressWarnings("null")
    public void delete(Long id) {
        Encadreur existant = findById(id);
        
        // Suppression en cascade des thèmes liés
        List<com.labe.stages.entity.Theme> themes = themeRepository.findByEncadreurId(id);
        for (com.labe.stages.entity.Theme t : themes) {
            themeService.delete(t.getId());
        }
        
        // Suppression du compte de connexion
        userRepository.findByEmail(existant.getEmail()).ifPresent(user -> userRepository.delete(user));
        
        encadreurRepository.delete(Objects.requireNonNull(existant));
    }
}
