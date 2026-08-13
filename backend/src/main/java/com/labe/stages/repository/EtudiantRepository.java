package com.labe.stages.repository;

import com.labe.stages.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
    Optional<Etudiant> findByMatricule(String matricule);
    Optional<Etudiant> findByEmail(String email);
    boolean existsByMatricule(String matricule);
    boolean existsByEmail(String email);
    List<Etudiant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrMatriculeContainingIgnoreCase(
            String nom, String prenom, String matricule);
}
