package com.labe.stages.service;

import com.labe.stages.entity.Encadreur;
import com.labe.stages.entity.Etudiant;
import com.labe.stages.entity.StatutTheme;
import com.labe.stages.entity.Theme;
import com.labe.stages.exception.BusinessException;
import com.labe.stages.exception.ResourceNotFoundException;
import com.labe.stages.repository.EncadreurRepository;
import com.labe.stages.repository.EtudiantRepository;
import com.labe.stages.repository.ThemeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class ThemeService {

    @Autowired
    private ThemeRepository themeRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private EncadreurRepository encadreurRepository;
    @Autowired
    private EmailService emailService;

    public List<Theme> findAll() {
        return themeRepository.findAll();
    }

    public List<Theme> search(StatutTheme statut, String domaine, String q) {
        String domaineParam = (domaine != null && domaine.isBlank()) ? null : domaine;
        String qParam = (q != null && q.isBlank()) ? null : q;
        return themeRepository.search(statut, domaineParam, qParam);
    }

    public Theme findById(Long id) {
        return themeRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Thème introuvable avec l'id : " + id));
    }

    @Transactional
    public Theme create(Theme theme) {
        if (themeRepository.existsByTitre(theme.getTitre())) {
            throw new BusinessException("Le titre '" + theme.getTitre() + "' est déjà utilisé");
        }
        Etudiant etudiant = etudiantRepository.findById(Objects.requireNonNull(theme.getEtudiant().getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable avec l'id : " + theme.getEtudiant().getId()));
        Encadreur encadreur = encadreurRepository.findById(Objects.requireNonNull(theme.getEncadreur().getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Encadreur introuvable avec l'id : " + theme.getEncadreur().getId()));

        verifierEtudiantSansTheme(etudiant.getId(), null);
        verifierCapaciteEncadreur(encadreur, null);

        theme.setId(null);
        theme.setEtudiant(etudiant);
        theme.setEncadreur(encadreur);
        if (theme.getStatut() == null) {
            theme.setStatut(StatutTheme.EN_ATTENTE);
        }
        return themeRepository.save(theme);
    }

    @Transactional
    public Theme update(Long id, Theme payload) {
        Theme existant = findById(id);

        if (!existant.getTitre().equalsIgnoreCase(payload.getTitre())
                && themeRepository.existsByTitre(payload.getTitre())) {
            throw new BusinessException("Le titre '" + payload.getTitre() + "' est déjà utilisé");
        }

        Etudiant etudiant = etudiantRepository.findById(Objects.requireNonNull(payload.getEtudiant().getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable avec l'id : " + payload.getEtudiant().getId()));
        Encadreur encadreur = encadreurRepository.findById(Objects.requireNonNull(payload.getEncadreur().getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Encadreur introuvable avec l'id : " + payload.getEncadreur().getId()));

        verifierEtudiantSansTheme(etudiant.getId(), id);
        verifierCapaciteEncadreur(encadreur, id);

        existant.setTitre(payload.getTitre());
        existant.setDescription(payload.getDescription());
        existant.setDomaine(payload.getDomaine());
        existant.setStatut(payload.getStatut());
        existant.setEtudiant(etudiant);
        existant.setEncadreur(encadreur);
        return themeRepository.save(existant);
    }

    @Transactional
    public Theme changerStatut(Long id, StatutTheme statut) {
        Theme existant = findById(id);
        validerTransition(existant.getStatut(), statut);
        existant.setStatut(statut);
        Theme saved = themeRepository.save(existant);
        
        // Envoi de notification email
        String etudiantEmail = saved.getEtudiant().getEmail();
        String sujet = "Mise à jour du statut de votre thème : " + saved.getTitre();
        String message = "Bonjour " + saved.getEtudiant().getPrenom() + ",\n\n" +
                         "Le statut de votre thème de projet/stage a été mis à jour.\n" +
                         "Nouveau statut : " + statut + "\n\n" +
                         "Connectez-vous sur LabéStages pour plus de détails.\n\n" +
                         "Cordialement,\nL'équipe LabéStages";
        emailService.sendEmail(etudiantEmail, sujet, message);
        
        return saved;
    }

    @Autowired
    private com.labe.stages.repository.TacheRepository tacheRepository;

    @Transactional
    public void delete(Long id) {
        Theme existant = findById(id);
        
        // Suppression en cascade des tâches associées
        List<com.labe.stages.entity.Tache> taches = tacheRepository.findByThemeIdOrderByDateCreationDesc(id);
        if (!taches.isEmpty()) {
            tacheRepository.deleteAll(taches);
        }
        
        themeRepository.delete(Objects.requireNonNull(existant));
    }

    private void verifierEtudiantSansTheme(Long etudiantId, Long themeIdExclu) {
        long count = themeIdExclu == null
                ? themeRepository.countByEtudiantId(etudiantId)
                : themeRepository.countByEtudiantIdAndIdNot(etudiantId, themeIdExclu);
        if (count > 0) {
            throw new BusinessException("Cet étudiant est déjà rattaché à un thème de projet");
        }
    }

    private void verifierCapaciteEncadreur(Encadreur encadreur, Long themeIdExclu) {
        long projets = themeRepository.countByEncadreurId(encadreur.getId());
        if (themeIdExclu != null) {
            Theme existant = themeRepository.findById(themeIdExclu).orElse(null);
            if (existant != null && existant.getEncadreur().getId().equals(encadreur.getId())) {
                return;
            }
        }
        if (projets >= encadreur.getDisponibilite()) {
            throw new BusinessException(
                    "L'encadreur " + encadreur.getNom() + " a atteint sa capacité maximale (" + encadreur.getDisponibilite() + " projet(s))");
        }
    }

    private void validerTransition(StatutTheme actuel, StatutTheme cible) {
        if (actuel == cible) {
            return;
        }
        if (actuel == StatutTheme.SOUTENU) {
            throw new BusinessException("Un thème soutenu ne peut plus changer de statut");
        }
        if (actuel == StatutTheme.REJETE && cible != StatutTheme.EN_ATTENTE) {
            throw new BusinessException("Un thème rejeté ne peut être remis qu'en attente");
        }
    }
}
