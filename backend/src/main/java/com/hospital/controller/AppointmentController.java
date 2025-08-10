package com.hospital.controller;

import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        List<Appointment> appointments = appointmentRepository.findByIsActiveTrue();
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable Long id) {
        Optional<Appointment> appointment = appointmentRepository.findById(id);
        return appointment.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createAppointment(@Valid @RequestBody Appointment appointment) {
        // Validate doctor exists
        if (appointment.getDoctor() == null || appointment.getDoctor().getId() == null) {
            return ResponseEntity.badRequest().body("Doctor is required");
        }
        
        Optional<Doctor> doctor = doctorRepository.findById(appointment.getDoctor().getId());
        if (doctor.isEmpty()) {
            return ResponseEntity.badRequest().body("Doctor not found");
        }

        // Validate patient exists
        if (appointment.getPatient() == null || appointment.getPatient().getId() == null) {
            return ResponseEntity.badRequest().body("Patient is required");
        }
        
        Optional<Patient> patient = patientRepository.findById(appointment.getPatient().getId());
        if (patient.isEmpty()) {
            return ResponseEntity.badRequest().body("Patient not found");
        }

        // Check for duplicate appointment (same doctor, patient, date, and time)
        if (appointment.getAppointmentDate() != null) {
            List<Appointment> existingAppointments = appointmentRepository
                    .findByDoctorAndPatientAndAppointmentDateBetween(
                            doctor.get(),
                            patient.get(),
                            appointment.getAppointmentDate().minusMinutes(30),
                            appointment.getAppointmentDate().plusMinutes(30)
                    );
            
            if (!existingAppointments.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("An appointment already exists for this doctor and patient at the specified time");
            }
        }

        // Check for doctor availability (no overlapping appointments)
        if (appointment.getAppointmentDate() != null) {
            List<Appointment> doctorAppointments = appointmentRepository
                    .findByDoctorAndAppointmentDateBetween(
                            doctor.get(),
                            appointment.getAppointmentDate().minusMinutes(30),
                            appointment.getAppointmentDate().plusMinutes(30)
                    );
            
            if (!doctorAppointments.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("Doctor is not available at the specified time");
            }
        }

        appointment.setDoctor(doctor.get());
        appointment.setPatient(patient.get());
        appointment.setActive(true);
        
        if (appointment.getStatus() == null) {
            appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        }

        Appointment savedAppointment = appointmentRepository.save(appointment);
        return ResponseEntity.ok(savedAppointment);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAppointment(@PathVariable Long id, @Valid @RequestBody Appointment appointment) {
        Optional<Appointment> existingAppointment = appointmentRepository.findById(id);
        if (existingAppointment.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Appointment existing = existingAppointment.get();

        // Validate doctor exists if changed
        if (appointment.getDoctor() != null && appointment.getDoctor().getId() != null) {
            Optional<Doctor> doctor = doctorRepository.findById(appointment.getDoctor().getId());
            if (doctor.isEmpty()) {
                return ResponseEntity.badRequest().body("Doctor not found");
            }
            existing.setDoctor(doctor.get());
        }

        // Validate patient exists if changed
        if (appointment.getPatient() != null && appointment.getPatient().getId() != null) {
            Optional<Patient> patient = patientRepository.findById(appointment.getPatient().getId());
            if (patient.isEmpty()) {
                return ResponseEntity.badRequest().body("Patient not found");
            }
            existing.setPatient(patient.get());
        }

        // Check for duplicate appointment if time changed
        if (appointment.getAppointmentDate() != null && 
            !appointment.getAppointmentDate().equals(existing.getAppointmentDate())) {
            
            List<Appointment> existingAppointments = appointmentRepository
                    .findByDoctorAndPatientAndAppointmentDateBetween(
                            existing.getDoctor(),
                            existing.getPatient(),
                            appointment.getAppointmentDate().minusMinutes(30),
                            appointment.getAppointmentDate().plusMinutes(30)
                    );
            
            // Exclude current appointment from duplicate check
            existingAppointments.removeIf(a -> a.getId().equals(id));
            
            if (!existingAppointments.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("An appointment already exists for this doctor and patient at the specified time");
            }
        }

        // Update fields
        if (appointment.getAppointmentDate() != null) {
            existing.setAppointmentDate(appointment.getAppointmentDate());
        }
        if (appointment.getStatus() != null) {
            existing.setStatus(appointment.getStatus());
        }
        if (appointment.getAppointmentType() != null) {
            existing.setAppointmentType(appointment.getAppointmentType());
        }
        if (appointment.getNotes() != null) {
            existing.setNotes(appointment.getNotes());
        }

        Appointment updatedAppointment = appointmentRepository.save(existing);
        return ResponseEntity.ok(updatedAppointment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAppointment(@PathVariable Long id) {
        Optional<Appointment> appointment = appointmentRepository.findById(id);
        if (appointment.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Appointment existing = appointment.get();
        existing.setActive(false);
        appointmentRepository.save(existing);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<Appointment>> getAppointmentsByDoctor(@PathVariable Long doctorId) {
        Optional<Doctor> doctor = doctorRepository.findById(doctorId);
        if (doctor.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        List<Appointment> appointments = appointmentRepository.findByDoctorAndIsActiveTrue(doctor.get());
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Appointment>> getAppointmentsByPatient(@PathVariable Long patientId) {
        Optional<Patient> patient = patientRepository.findById(patientId);
        if (patient.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        List<Appointment> appointments = appointmentRepository.findByPatientAndIsActiveTrue(patient.get());
        return ResponseEntity.ok(appointments);
    }
}
