package com.hospital.config;

import com.hospital.entity.*;
import com.hospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Initialize data only if no users exist
        if (userRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        User admin = null;
        User doctor = null;
        User receptionist = null;
        
        try {
            // Create Users
            admin = new User("admin", passwordEncoder.encode("admin123"), "admin@hospital.com", "System Administrator", User.Role.ADMIN);
            doctor = new User("doctor", passwordEncoder.encode("doctor123"), "doctor@hospital.com", "Dr. John Smith", User.Role.DOCTOR);
            receptionist = new User("receptionist", passwordEncoder.encode("receptionist123"), "receptionist@hospital.com", "Jane Doe", User.Role.RECEPTIONIST);

            userRepository.save(admin);
            userRepository.save(doctor);
            userRepository.save(receptionist);
        } catch (Exception e) {
            System.err.println("Error initializing users: " + e.getMessage());
            // Continue with other data initialization
        }

        // Create Departments
        Department cardiology = new Department("Cardiology", "Heart and cardiovascular system treatment");
        Department pediatrics = new Department("Pediatrics", "Medical care for infants, children, and adolescents");
        Department neurology = new Department("Neurology", "Nervous system disorders treatment");
        Department orthopedics = new Department("Orthopedics", "Bone and joint treatment");

        departmentRepository.save(cardiology);
        departmentRepository.save(pediatrics);
        departmentRepository.save(neurology);
        departmentRepository.save(orthopedics);

        // Create Doctors
        Doctor drSmith = new Doctor("John", "Smith", "john.smith@hospital.com", "Cardiologist");
        drSmith.setPhoneNumber("+1234567890");
        drSmith.setLicenseNumber("MD123456");
        drSmith.setYearsOfExperience(15);
        drSmith.setDepartment(cardiology);
        if (doctor != null) {
            drSmith.setUser(doctor);
        }

        Doctor drJohnson = new Doctor("Sarah", "Johnson", "sarah.johnson@hospital.com", "Pediatrician");
        drJohnson.setPhoneNumber("+1234567891");
        drJohnson.setLicenseNumber("MD123457");
        drJohnson.setYearsOfExperience(10);
        drJohnson.setDepartment(pediatrics);

        doctorRepository.save(drSmith);
        doctorRepository.save(drJohnson);

        // Create Patients
        Patient patient1 = new Patient("Alice", "Johnson", "alice.johnson@email.com");
        patient1.setPhoneNumber("+1987654321");
        patient1.setDateOfBirth(LocalDate.of(1985, 5, 15));
        patient1.setGender(Patient.Gender.FEMALE);
        patient1.setBloodGroup(Patient.BloodGroup.A_POSITIVE);
        patient1.setAddress("123 Main St, City, State");
        patient1.setEmergencyContact("Bob Johnson");
        patient1.setEmergencyContactPhone("+1987654322");
        patient1.setMedicalHistory("Hypertension, Diabetes");
        patient1.setAllergies("Penicillin");

        Patient patient2 = new Patient("Bob", "Wilson", "bob.wilson@email.com");
        patient2.setPhoneNumber("+1987654323");
        patient2.setDateOfBirth(LocalDate.of(1990, 8, 22));
        patient2.setGender(Patient.Gender.MALE);
        patient2.setBloodGroup(Patient.BloodGroup.O_POSITIVE);
        patient2.setAddress("456 Oak Ave, City, State");
        patient2.setEmergencyContact("Carol Wilson");
        patient2.setEmergencyContactPhone("+1987654324");

        patientRepository.save(patient1);
        patientRepository.save(patient2);

        // Create Appointments
        Appointment appointment1 = new Appointment(patient1, drSmith, LocalDateTime.now().plusDays(1));
        appointment1.setAppointmentType(Appointment.AppointmentType.CONSULTATION);
        appointment1.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        appointment1.setNotes("Regular checkup for hypertension");

        Appointment appointment2 = new Appointment(patient2, drJohnson, LocalDateTime.now().plusDays(2));
        appointment2.setAppointmentType(Appointment.AppointmentType.ROUTINE_CHECKUP);
        appointment2.setStatus(Appointment.AppointmentStatus.SCHEDULED);

        appointmentRepository.save(appointment1);
        appointmentRepository.save(appointment2);

        // Create Medical Records
        MedicalRecord record1 = new MedicalRecord(patient1, drSmith, "Hypertension");
        record1.setSymptoms("High blood pressure, headaches");
        record1.setTreatmentPlan("Lifestyle changes, medication");
        record1.setPrescriptions("Lisinopril 10mg daily");
        record1.setVitalSigns("BP: 140/90, HR: 72, Temp: 98.6");
        record1.setNotes("Patient responding well to treatment");

        MedicalRecord record2 = new MedicalRecord(patient2, drJohnson, "Annual physical");
        record2.setSymptoms("No symptoms");
        record2.setTreatmentPlan("Continue healthy lifestyle");
        record2.setVitalSigns("BP: 120/80, HR: 68, Temp: 98.4");
        record2.setNotes("Patient in good health");

        medicalRecordRepository.save(record1);
        medicalRecordRepository.save(record2);

        System.out.println("Sample data initialized successfully!");
    }
}
