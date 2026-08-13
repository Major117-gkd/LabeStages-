package com.labe.stages.controller;

import com.labe.stages.dto.DashboardDTO;
import com.labe.stages.dto.EncadreurDashboardDTO;
import com.labe.stages.dto.EtudiantDashboardDTO;
import com.labe.stages.entity.Encadreur;
import com.labe.stages.entity.StatutTache;
import com.labe.stages.entity.StatutTheme;
import com.labe.stages.repository.EncadreurRepository;
import com.labe.stages.repository.EtudiantRepository;
import com.labe.stages.repository.TacheRepository;
import com.labe.stages.repository.ThemeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private EncadreurRepository encadreurRepository;
    @Autowired
    private ThemeRepository themeRepository;
    @Autowired
    private TacheRepository tacheRepository;

    @GetMapping
    public ResponseEntity<DashboardDTO> getDashboard() {
        long totalEtudiants = etudiantRepository.count();
        long totalThemes = themeRepository.count();
        long etudiantsSansTheme = Math.max(0, totalEtudiants - totalThemes);

        long encadreursSatures = encadreurRepository.findAll().stream()
                .filter(this::estSature)
                .count();

        DashboardDTO dto = new DashboardDTO(
                totalEtudiants,
                encadreurRepository.count(),
                totalThemes,
                themeRepository.countByStatut(StatutTheme.VALIDE),
                themeRepository.countByStatut(StatutTheme.EN_ATTENTE),
                themeRepository.countByStatut(StatutTheme.REJETE),
                themeRepository.countByStatut(StatutTheme.SOUTENU),
                etudiantsSansTheme,
                encadreursSatures
        );

        // Les 5 derniers thèmes soumis
        var page = themeRepository.findAll(PageRequest.of(0, 5, org.springframework.data.domain.Sort.by("dateCreation").descending()));
        java.util.List<DashboardDTO.ThemeRecent> recents = page.getContent().stream().map(t -> {
            DashboardDTO.ThemeRecent r = new DashboardDTO.ThemeRecent();
            r.setId(t.getId());
            r.setTitre(t.getTitre());
            r.setStatut(t.getStatut().name());
            if (t.getEtudiant() != null) {
                r.setEtudiantNom(t.getEtudiant().getNom());
                r.setEtudiantPrenom(t.getEtudiant().getPrenom());
            }
            if (t.getEncadreur() != null) {
                r.setEncadreurNom(t.getEncadreur().getNom());
            }
            if (t.getDateCreation() != null) {
                r.setDateCreation(t.getDateCreation().toLocalDate().toString());
            }
            return r;
        }).collect(java.util.stream.Collectors.toList());
        dto.setThemesRecents(recents);

        return ResponseEntity.ok(dto);
    }

    private boolean estSature(Encadreur encadreur) {
        if (encadreur.getId() == null) {
            return false;
        }
        long projets = themeRepository.countByEncadreurId(encadreur.getId());
        int capacite = encadreur.getDisponibilite() != null ? encadreur.getDisponibilite() : 0;
        return capacite > 0 && projets >= capacite;
    }

    @GetMapping("/etudiant")
    public ResponseEntity<EtudiantDashboardDTO> getDashboardEtudiant(@AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails.getUsername();
        EtudiantDashboardDTO dto = new EtudiantDashboardDTO();

        // Info etudiant
        etudiantRepository.findByEmail(email).ifPresent(etudiant -> {
            dto.setEtudiantNom(etudiant.getNom());
            dto.setEtudiantPrenom(etudiant.getPrenom());
            dto.setEtudiantMatricule(etudiant.getMatricule());
            dto.setEtudiantNiveau(etudiant.getNiveau());
        });

        // Thème + Encadreur + Kanban
        themeRepository.findFirstByEtudiantEmailOrderByDateCreationDesc(email).ifPresent(theme -> {
            dto.setThemeId(theme.getId());
            dto.setThemeTitre(theme.getTitre());
            dto.setThemeDomaine(theme.getDomaine());
            dto.setThemeStatut(theme.getStatut().name());
            dto.setRapportSoumis(theme.getRapportPath() != null && !theme.getRapportPath().isBlank());

            if (theme.getEncadreur() != null) {
                dto.setEncadreurNom(theme.getEncadreur().getNom());
                dto.setEncadreurPrenom(""); // Encadreur n'a pas de prénom séparé
                dto.setEncadreurEmail(theme.getEncadreur().getEmail());
                dto.setEncadreurSpecialite(theme.getEncadreur().getSpecialite());
            }

            Long themeId = theme.getId();
            dto.setTachesTotal(tacheRepository.countByThemeId(themeId));
            dto.setTachesTerminees(tacheRepository.countByThemeIdAndStatut(themeId, StatutTache.TERMINE));
            dto.setTachesEnCours(tacheRepository.countByThemeIdAndStatut(themeId, StatutTache.EN_COURS));
            dto.setTachesAFaire(tacheRepository.countByThemeIdAndStatut(themeId, StatutTache.A_FAIRE));
        });

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/encadreur")
    public ResponseEntity<EncadreurDashboardDTO> getDashboardEncadreur(@AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails.getUsername();
        EncadreurDashboardDTO dto = new EncadreurDashboardDTO();

        encadreurRepository.findByEmail(email).ifPresent(encadreur -> {
            dto.setEncadreurNom(encadreur.getNom());
            dto.setEncadreurEmail(encadreur.getEmail());
            dto.setEncadreurSpecialite(encadreur.getSpecialite());
            dto.setDisponibilite(encadreur.getDisponibilite() != null ? encadreur.getDisponibilite() : 0);

            java.util.List<com.labe.stages.entity.Theme> themes =
                themeRepository.findByEncadreurIdOrderByDateCreationDesc(encadreur.getId());

            dto.setNombreProjetsSuivis(themes.size());
            dto.setNombreProjetsEnAttente(themes.stream().filter(t -> t.getStatut() == StatutTheme.EN_ATTENTE).count());
            dto.setNombreProjetsValides(themes.stream().filter(t -> t.getStatut() == StatutTheme.VALIDE).count());
            dto.setNombreProjetsRejetes(themes.stream().filter(t -> t.getStatut() == StatutTheme.REJETE).count());
            dto.setNombreProjetsSoutenus(themes.stream().filter(t -> t.getStatut() == StatutTheme.SOUTENU).count());

            java.util.List<EncadreurDashboardDTO.ThemeResume> resumes = themes.stream().map(t -> {
                EncadreurDashboardDTO.ThemeResume r = new EncadreurDashboardDTO.ThemeResume();
                r.setId(t.getId());
                r.setTitre(t.getTitre());
                r.setDomaine(t.getDomaine());
                r.setStatut(t.getStatut().name());
                r.setRapportSoumis(t.getRapportPath() != null && !t.getRapportPath().isBlank());
                if (t.getEtudiant() != null) {
                    r.setEtudiantNom(t.getEtudiant().getNom());
                    r.setEtudiantPrenom(t.getEtudiant().getPrenom());
                }
                return r;
            }).collect(java.util.stream.Collectors.toList());

            dto.setThemes(resumes);
        });

        return ResponseEntity.ok(dto);
    }
}
