package com.labe.stages.repository;

import com.labe.stages.entity.StatutTheme;
import com.labe.stages.entity.Theme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ThemeRepository extends JpaRepository<Theme, Long> {
    Optional<Theme> findFirstByEtudiantEmailOrderByDateCreationDesc(String email);
    Optional<Theme> findByTitre(String titre);
    boolean existsByTitre(String titre);
    long countByStatut(StatutTheme statut);
    long countByEtudiantId(Long etudiantId);
    long countByEncadreurId(Long encadreurId);
    long countByEtudiantIdAndIdNot(Long etudiantId, Long id);
    List<Theme> findByEtudiantId(Long etudiantId);
    List<Theme> findByEncadreurId(Long encadreurId);
    List<Theme> findByEncadreurIdOrderByDateCreationDesc(Long encadreurId);

    @Query("SELECT t FROM Theme t WHERE " +
           "(:statut IS NULL OR t.statut = :statut) AND " +
           "(:domaine IS NULL OR :domaine = '' OR LOWER(t.domaine) LIKE LOWER(CONCAT('%', :domaine, '%'))) AND " +
           "(:q IS NULL OR :q = '' OR LOWER(t.titre) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(t.description) LIKE LOWER(CONCAT('%', :q, '%'))) " +
           "ORDER BY t.dateCreation DESC")
    List<Theme> search(@Param("statut") StatutTheme statut,
                       @Param("domaine") String domaine,
                       @Param("q") String q);
}
