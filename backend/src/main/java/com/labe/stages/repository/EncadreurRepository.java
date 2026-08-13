package com.labe.stages.repository;

import com.labe.stages.entity.Encadreur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EncadreurRepository extends JpaRepository<Encadreur, Long> {
    Optional<Encadreur> findByEmail(String email);
    boolean existsByEmail(String email);
}
