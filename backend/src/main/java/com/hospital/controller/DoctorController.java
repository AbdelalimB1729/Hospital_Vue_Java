package com.hospital.controller;

import com.hospital.entity.Doctor;
import com.hospital.entity.Department;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "*")
public class DoctorController {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @GetMapping
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        List<Doctor> doctors = doctorRepository.findByIsActiveTrue();
        return ResponseEntity.ok(doctors);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable Long id) {
        Optional<Doctor> doctor = doctorRepository.findById(id);
        return doctor.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createDoctor(@Valid @RequestBody Doctor doctor) {
        // Check if email already exists
        if (doctorRepository.existsByEmail(doctor.getEmail())) {
            return ResponseEntity.badRequest()
                    .body("Doctor with email " + doctor.getEmail() + " already exists");
        }

        // Check if license number already exists
        if (doctor.getLicenseNumber() != null && 
            doctorRepository.existsByLicenseNumber(doctor.getLicenseNumber())) {
            return ResponseEntity.badRequest()
                    .body("Doctor with license number " + doctor.getLicenseNumber() + " already exists");
        }

        // Validate department exists if provided
        if (doctor.getDepartment() != null && doctor.getDepartment().getId() != null) {
            Optional<Department> department = departmentRepository.findById(doctor.getDepartment().getId());
            if (department.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("Department with ID " + doctor.getDepartment().getId() + " not found");
            }
            doctor.setDepartment(department.get());
        }

        doctor.setActive(true);
        Doctor savedDoctor = doctorRepository.save(doctor);
        return ResponseEntity.ok(savedDoctor);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDoctor(@PathVariable Long id, @Valid @RequestBody Doctor doctor) {
        Optional<Doctor> existingDoctor = doctorRepository.findById(id);
        if (existingDoctor.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Doctor existing = existingDoctor.get();

        // Check if email already exists for different doctor
        if (!existing.getEmail().equals(doctor.getEmail()) && 
            doctorRepository.existsByEmail(doctor.getEmail())) {
            return ResponseEntity.badRequest()
                    .body("Doctor with email " + doctor.getEmail() + " already exists");
        }

        // Check if license number already exists for different doctor
        if (doctor.getLicenseNumber() != null && 
            !doctor.getLicenseNumber().equals(existing.getLicenseNumber()) &&
            doctorRepository.existsByLicenseNumber(doctor.getLicenseNumber())) {
            return ResponseEntity.badRequest()
                    .body("Doctor with license number " + doctor.getLicenseNumber() + " already exists");
        }

        // Validate department exists if provided
        if (doctor.getDepartment() != null && doctor.getDepartment().getId() != null) {
            Optional<Department> department = departmentRepository.findById(doctor.getDepartment().getId());
            if (department.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("Department with ID " + doctor.getDepartment().getId() + " not found");
            }
            doctor.setDepartment(department.get());
        }

        // Update fields
        existing.setFirstName(doctor.getFirstName());
        existing.setLastName(doctor.getLastName());
        existing.setEmail(doctor.getEmail());
        existing.setPhoneNumber(doctor.getPhoneNumber());
        existing.setSpecialty(doctor.getSpecialty());
        existing.setLicenseNumber(doctor.getLicenseNumber());
        existing.setYearsOfExperience(doctor.getYearsOfExperience());
        existing.setDepartment(doctor.getDepartment());

        Doctor updatedDoctor = doctorRepository.save(existing);
        return ResponseEntity.ok(updatedDoctor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDoctor(@PathVariable Long id) {
        Optional<Doctor> doctor = doctorRepository.findById(id);
        if (doctor.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Doctor existing = doctor.get();
        existing.setActive(false);
        doctorRepository.save(existing);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<Doctor>> getDoctorsByDepartment(@PathVariable Long departmentId) {
        Optional<Department> department = departmentRepository.findById(departmentId);
        if (department.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        List<Doctor> doctors = doctorRepository.findByDepartmentAndIsActiveTrue(department.get());
        return ResponseEntity.ok(doctors);
    }
}
