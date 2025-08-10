package com.hospital.repository;

import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctor(Doctor doctor);
    List<Appointment> findByPatient(Patient patient);
    List<Appointment> findByDoctorAndAppointmentDateBetween(Doctor doctor, LocalDateTime start, LocalDateTime end);
    List<Appointment> findByPatientAndAppointmentDateBetween(Patient patient, LocalDateTime start, LocalDateTime end);
    List<Appointment> findByAppointmentDateBetween(LocalDateTime start, LocalDateTime end);
    
    // New methods for active appointments
    List<Appointment> findByIsActiveTrue();
    List<Appointment> findByDoctorAndIsActiveTrue(Doctor doctor);
    List<Appointment> findByPatientAndIsActiveTrue(Patient patient);
    
    // Methods for duplicate checking
    List<Appointment> findByDoctorAndPatientAndAppointmentDateBetween(Doctor doctor, Patient patient, LocalDateTime start, LocalDateTime end);
}
