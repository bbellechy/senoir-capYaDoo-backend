package com.example.senoir_project_capYaDoo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "master_medications")
@Getter
@Setter
public class MasterMedicationEntity {

    @Id
    @Column(columnDefinition = "uuid", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "tradename_th")
    private String tradenameTh;

    @Column(name = "tradename_en")
    private String tradenameEn;

    @Column(name = "basic_dose_form")
    private String basicDoseForm;

    @Column(name = "dose_form_th")
    private String doseFormTh;

    @Column(name = "dose_form_en")
    private String doseFormEn;

    @Column(name = "category_use")
    private String categoryUse;

    @Column(name = "legislation_class")
    private String legislationClass;

    @Column(name = "indication")
    private String indication;
}
