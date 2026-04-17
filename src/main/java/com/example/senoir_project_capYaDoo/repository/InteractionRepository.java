package com.example.senoir_project_capYaDoo.repository;

import com.example.senoir_project_capYaDoo.entity.InteractionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface InteractionRepository extends JpaRepository<InteractionEntity, UUID> {

    @Query("""
        SELECT DISTINCT i FROM InteractionEntity i
        JOIN i.interactionDrugs id1
        JOIN i.interactionDrugs id2
        WHERE id1.masterMedication.id = :newDrugId
          AND id2.masterMedication.id IN :existingDrugIds
          AND id1.id <> id2.id
    """)
    List<InteractionEntity> findInteractions(@Param("newDrugId") UUID newDrugId, @Param("existingDrugIds") List<UUID> existingDrugIds);
}
