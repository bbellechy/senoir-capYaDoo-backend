package com.example.senoir_project_capYaDoo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "master_medications")
@Getter
@Setter
public class MasterMedicationEntity {

    @Id
    @GeneratedValue
    @GenericGenerator(name = "uuid-generator", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "tpu_code")
    private String tpuCode;

    @Column(name = "trade_name")
    private String tradeName;

    @Column(name = "approval_date")
    private LocalDate approvalDate;

    @Column(name = "validity_date")
    private LocalDate validityDate;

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

    @Column(name = "indication", columnDefinition = "text")
    private String indication;

    @Column(name = "licensee_name")
    private String licenseeName;
}