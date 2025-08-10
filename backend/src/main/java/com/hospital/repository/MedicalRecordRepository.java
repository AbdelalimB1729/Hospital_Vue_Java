package com.hospital.repository;

import com.hospital.entity.MedicalRecord;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<MedicalRecord> findByPatient(Patient patient);
    List<MedicalRecord> findByDoctor(Doctor doctor);
    List<MedicalRecord> findByPatientOrderByVisitDateDesc(Patient patient);
    List<MedicalRecord> findByDoctorOrderByVisitDateDesc(Doctor doctor);
    
    // New methods for active records
    List<MedicalRecord> findByIsActiveTrue();
    List<MedicalRecord> findByPatientAndIsActiveTrue(Patient patient);
    List<MedicalRecord> findByDoctorAndIsActiveTrue(Doctor doctor);
}
