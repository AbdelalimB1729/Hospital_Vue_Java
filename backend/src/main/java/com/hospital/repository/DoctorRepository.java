package com.hospital.repository;

import com.hospital.entity.Doctor;
import com.hospital.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    List<Doctor> findByIsActiveTrue();
    List<Doctor> findByDepartment(Department department);
    List<Doctor> findByDepartmentAndIsActiveTrue(Department department);
    boolean existsByEmail(String email);
    boolean existsByLicenseNumber(String licenseNumber);
}
