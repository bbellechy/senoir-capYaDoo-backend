package com.example.senoir_project_capYaDoo.repository;

import com.example.senoir_project_capYaDoo.entity.DrugInteractionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface DrugInteractionRepository extends JpaRepository<DrugInteractionEntity, UUID> {

    @Query("SELECT d FROM DrugInteractionEntity d WHERE (d.drugA.id = :newDrugId AND d.drugB.id IN :existingDrugIds) OR (d.drugB.id = :newDrugId AND d.drugA.id IN :existingDrugIds)")
    List<DrugInteractionEntity> findInteractionsByNewDrugAndExistingDrugs(@Param("newDrugId") UUID newDrugId, @Param("existingDrugIds") List<UUID> existingDrugIds);
}
