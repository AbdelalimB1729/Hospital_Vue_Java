package com.hospital.controller;

import com.hospital.entity.MedicalRecord;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.repository.MedicalRecordRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/medical-records")
@CrossOrigin(origins = "*")
public class MedicalRecordController {

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @GetMapping
    public ResponseEntity<List<MedicalRecord>> getAllMedicalRecords() {
        List<MedicalRecord> medicalRecords = medicalRecordRepository.findByIsActiveTrue();
        return ResponseEntity.ok(medicalRecords);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalRecord> getMedicalRecordById(@PathVariable Long id) {
        Optional<MedicalRecord> medicalRecord = medicalRecordRepository.findById(id);
        return medicalRecord.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createMedicalRecord(@Valid @RequestBody MedicalRecord medicalRecord) {
        // Validate doctor exists
        if (medicalRecord.getDoctor() == null || medicalRecord.getDoctor().getId() == null) {
            return ResponseEntity.badRequest().body("Doctor is required");
        }
        
        Optional<Doctor> doctor = doctorRepository.findById(medicalRecord.getDoctor().getId());
        if (doctor.isEmpty()) {
            return ResponseEntity.badRequest().body("Doctor not found");
        }

        // Validate patient exists
        if (medicalRecord.getPatient() == null || medicalRecord.getPatient().getId() == null) {
            return ResponseEntity.badRequest().body("Patient is required");
        }
        
        Optional<Patient> patient = patientRepository.findById(medicalRecord.getPatient().getId());
        if (patient.isEmpty()) {
            return ResponseEntity.badRequest().body("Patient not found");
        }

        medicalRecord.setDoctor(doctor.get());
        medicalRecord.setPatient(patient.get());
        medicalRecord.setActive(true);

        MedicalRecord savedMedicalRecord = medicalRecordRepository.save(medicalRecord);
        return ResponseEntity.ok(savedMedicalRecord);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateMedicalRecord(@PathVariable Long id, @Valid @RequestBody MedicalRecord medicalRecord) {
        Optional<MedicalRecord> existingMedicalRecord = medicalRecordRepository.findById(id);
        if (existingMedicalRecord.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        MedicalRecord existing = existingMedicalRecord.get();

        // Validate doctor exists if changed
        if (medicalRecord.getDoctor() != null && medicalRecord.getDoctor().getId() != null) {
            Optional<Doctor> doctor = doctorRepository.findById(medicalRecord.getDoctor().getId());
            if (doctor.isEmpty()) {
                return ResponseEntity.badRequest().body("Doctor not found");
            }
            existing.setDoctor(doctor.get());
        }

        // Validate patient exists if changed
        if (medicalRecord.getPatient() != null && medicalRecord.getPatient().getId() != null) {
            Optional<Patient> patient = patientRepository.findById(medicalRecord.getPatient().getId());
            if (patient.isEmpty()) {
                return ResponseEntity.badRequest().body("Patient not found");
            }
            existing.setPatient(patient.get());
        }

        // Update fields
        if (medicalRecord.getDiagnosis() != null) {
            existing.setDiagnosis(medicalRecord.getDiagnosis());
        }
        if (medicalRecord.getTreatmentPlan() != null) {
            existing.setTreatmentPlan(medicalRecord.getTreatmentPlan());
        }
        if (medicalRecord.getPrescriptions() != null) {
            existing.setPrescriptions(medicalRecord.getPrescriptions());
        }
        if (medicalRecord.getNotes() != null) {
            existing.setNotes(medicalRecord.getNotes());
        }
        if (medicalRecord.getVisitDate() != null) {
            existing.setVisitDate(medicalRecord.getVisitDate());
        }

        MedicalRecord updatedMedicalRecord = medicalRecordRepository.save(existing);
        return ResponseEntity.ok(updatedMedicalRecord);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMedicalRecord(@PathVariable Long id) {
        Optional<MedicalRecord> medicalRecord = medicalRecordRepository.findById(id);
        if (medicalRecord.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        MedicalRecord existing = medicalRecord.get();
        existing.setActive(false);
        medicalRecordRepository.save(existing);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<MedicalRecord>> getMedicalRecordsByPatient(@PathVariable Long patientId) {
        Optional<Patient> patient = patientRepository.findById(patientId);
        if (patient.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        List<MedicalRecord> medicalRecords = medicalRecordRepository.findByPatientAndIsActiveTrue(patient.get());
        return ResponseEntity.ok(medicalRecords);
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<MedicalRecord>> getMedicalRecordsByDoctor(@PathVariable Long doctorId) {
        Optional<Doctor> doctor = doctorRepository.findById(doctorId);
        if (doctor.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        List<MedicalRecord> medicalRecords = medicalRecordRepository.findByDoctorAndIsActiveTrue(doctor.get());
        return ResponseEntity.ok(medicalRecords);
    }
}
