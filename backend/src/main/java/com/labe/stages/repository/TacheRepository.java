package com.labe.stages.repository;

import com.labe.stages.entity.StatutTache;
import com.labe.stages.entity.Tache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TacheRepository extends JpaRepository<Tache, Long> {
    List<Tache> findByThemeIdOrderByDateCreationDesc(Long themeId);
    long countByThemeIdAndStatut(Long themeId, StatutTache statut);
    long countByThemeId(Long themeId);
}
