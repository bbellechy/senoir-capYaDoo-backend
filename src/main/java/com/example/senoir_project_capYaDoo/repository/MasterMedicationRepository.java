package com.example.senoir_project_capYaDoo.repository;

import com.example.senoir_project_capYaDoo.entity.MasterMedicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MasterMedicationRepository extends JpaRepository<MasterMedicationEntity, UUID> {
    @Query("""
        SELECT m FROM MasterMedicationEntity m
        WHERE LOWER(m.tradenameTh) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(m.tradenameEn) LIKE LOWER(CONCAT('%', :keyword, '%'))
    """)
    List<MasterMedicationEntity> searchByTradename(@Param("keyword") String keyword);
}
