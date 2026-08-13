package com.labe.stages.service;

import com.labe.stages.entity.StatutTache;
import com.labe.stages.entity.Tache;
import com.labe.stages.entity.Theme;
import com.labe.stages.exception.ResourceNotFoundException;
import com.labe.stages.repository.TacheRepository;
import com.labe.stages.repository.ThemeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@SuppressWarnings("null")
public class TacheService {

    @Autowired
    private TacheRepository tacheRepository;
    
    @Autowired
    private ThemeRepository themeRepository;

    public List<Tache> getTachesByTheme(Long themeId) {
        if (!themeRepository.existsById(themeId)) {
            throw new ResourceNotFoundException("Thème non trouvé.");
        }
        return tacheRepository.findByThemeIdOrderByDateCreationDesc(themeId);
    }

    public Tache create(Long themeId, Tache tache) {
        Theme theme = themeRepository.findById(themeId)
            .orElseThrow(() -> new ResourceNotFoundException("Thème non trouvé avec l'id : " + themeId));
        tache.setTheme(theme);
        return tacheRepository.save(tache);
    }

    public Tache update(Long id, Tache updatedTache) {
        Tache existing = tacheRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Tâche non trouvée avec l'id : " + id));
        
        existing.setTitre(updatedTache.getTitre());
        existing.setDescription(updatedTache.getDescription());
        if (updatedTache.getStatut() != null) {
            existing.setStatut(updatedTache.getStatut());
        }
        
        return tacheRepository.save(existing);
    }

    public Tache updateStatut(Long id, StatutTache statut) {
        Tache existing = tacheRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Tâche non trouvée avec l'id : " + id));
        existing.setStatut(statut);
        return tacheRepository.save(existing);
    }

    public void delete(Long id) {
        if (!tacheRepository.existsById(id)) {
            throw new ResourceNotFoundException("Tâche non trouvée avec l'id : " + id);
        }
        tacheRepository.deleteById(id);
    }
}
