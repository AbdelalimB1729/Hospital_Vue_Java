package com.hospital.controller;

import com.hospital.entity.Patient;
import com.hospital.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "*")
public class PatientController {

    @Autowired
    private PatientRepository patientRepository;

    @GetMapping
    public ResponseEntity<List<Patient>> getAllPatients() {
        List<Patient> patients = patientRepository.findByIsActiveTrue();
        return ResponseEntity.ok(patients);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable Long id) {
        Optional<Patient> patient = patientRepository.findById(id);
        return patient.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createPatient(@Valid @RequestBody Patient patient) {
        // Check if email already exists
        if (patientRepository.existsByEmail(patient.getEmail())) {
            return ResponseEntity.badRequest()
                    .body("Patient with email " + patient.getEmail() + " already exists");
        }

        // Check if phone number already exists
        if (patient.getPhoneNumber() != null && 
            patientRepository.existsByPhoneNumber(patient.getPhoneNumber())) {
            return ResponseEntity.badRequest()
                    .body("Patient with phone number " + patient.getPhoneNumber() + " already exists");
        }

        patient.setActive(true);
        Patient savedPatient = patientRepository.save(patient);
        return ResponseEntity.ok(savedPatient);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePatient(@PathVariable Long id, @Valid @RequestBody Patient patient) {
        Optional<Patient> existingPatient = patientRepository.findById(id);
        if (existingPatient.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Patient existing = existingPatient.get();

        // Check if email already exists for different patient
        if (!existing.getEmail().equals(patient.getEmail()) && 
            patientRepository.existsByEmail(patient.getEmail())) {
            return ResponseEntity.badRequest()
                    .body("Patient with email " + patient.getEmail() + " already exists");
        }

        // Check if phone number already exists for different patient
        if (patient.getPhoneNumber() != null && 
            !patient.getPhoneNumber().equals(existing.getPhoneNumber()) &&
            patientRepository.existsByPhoneNumber(patient.getPhoneNumber())) {
            return ResponseEntity.badRequest()
                    .body("Patient with phone number " + patient.getPhoneNumber() + " already exists");
        }

        // Update fields
        existing.setFirstName(patient.getFirstName());
        existing.setLastName(patient.getLastName());
        existing.setEmail(patient.getEmail());
        existing.setPhoneNumber(patient.getPhoneNumber());
        existing.setDateOfBirth(patient.getDateOfBirth());
        existing.setGender(patient.getGender());
        existing.setAddress(patient.getAddress());
        existing.setEmergencyContact(patient.getEmergencyContact());

        Patient updatedPatient = patientRepository.save(existing);
        return ResponseEntity.ok(updatedPatient);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePatient(@PathVariable Long id) {
        Optional<Patient> patient = patientRepository.findById(id);
        if (patient.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Patient existing = patient.get();
        existing.setActive(false);
        patientRepository.save(existing);
        return ResponseEntity.ok().build();
    }
}
