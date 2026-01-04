package com.ebank.repository;

import com.ebank.entity.Compte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompteRepository extends JpaRepository<Compte, Long> {
    Optional<Compte> findByRib(String rib);
    boolean existsByRib(String rib);
    List<Compte> findByClientId(Long clientId);
    
    @Query("SELECT c FROM Compte c WHERE c.client.id = :clientId ORDER BY c.lastOperationDate DESC NULLS LAST, c.createdAt DESC")
    List<Compte> findByClientIdOrderByLastOperationDateDesc(@Param("clientId") Long clientId);
}



