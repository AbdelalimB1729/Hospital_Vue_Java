package com.hospital.controller;

import com.hospital.entity.Department;
import com.hospital.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/departments")
@CrossOrigin(origins = "*")
public class DepartmentController {

    @Autowired
    private DepartmentRepository departmentRepository;

    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartments() {
        List<Department> departments = departmentRepository.findByIsActiveTrue();
        return ResponseEntity.ok(departments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Department> getDepartmentById(@PathVariable Long id) {
        Optional<Department> department = departmentRepository.findById(id);
        return department.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createDepartment(@Valid @RequestBody Department department) {
        // Check if department name already exists
        if (departmentRepository.existsByName(department.getName())) {
            return ResponseEntity.badRequest()
                    .body("Department with name '" + department.getName() + "' already exists");
        }

        department.setActive(true);
        Department savedDepartment = departmentRepository.save(department);
        return ResponseEntity.ok(savedDepartment);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDepartment(@PathVariable Long id, @Valid @RequestBody Department department) {
        Optional<Department> existingDepartment = departmentRepository.findById(id);
        if (existingDepartment.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Department existing = existingDepartment.get();

        // Check if department name already exists for different department
        if (!existing.getName().equals(department.getName()) && 
            departmentRepository.existsByName(department.getName())) {
            return ResponseEntity.badRequest()
                    .body("Department with name '" + department.getName() + "' already exists");
        }

        // Update fields
        existing.setName(department.getName());
        existing.setDescription(department.getDescription());

        Department updatedDepartment = departmentRepository.save(existing);
        return ResponseEntity.ok(updatedDepartment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDepartment(@PathVariable Long id) {
        Optional<Department> department = departmentRepository.findById(id);
        if (department.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Department existing = department.get();
        existing.setActive(false);
        departmentRepository.save(existing);
        return ResponseEntity.ok().build();
    }
}
