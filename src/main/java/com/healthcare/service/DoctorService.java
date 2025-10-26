package com.healthcare.service;

import com.healthcare.model.Doctor;
import com.healthcare.model.Role;
import com.healthcare.repository.DoctorRepository;
import com.healthcare.repository.RoleRepository;
import com.healthcare.repository.PatientRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Optional;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final RoleRepository roleRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorService(DoctorRepository doctorRepository,
                         RoleRepository roleRepository,
                         PatientRepository patientRepository,
                         PasswordEncoder passwordEncoder) {
        this.doctorRepository = doctorRepository;
        this.roleRepository = roleRepository;
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Doctor> findAll() {
        return doctorRepository.findAll();
    }

    public Doctor createDoctor(String name, String specialization, String email, String rawPassword, boolean available) {
        // Enforce cross-entity unique email among doctors and patients
        if (doctorRepository.findByEmail(email).isPresent() || patientRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already in use by a user.");
        }
        Doctor d = new Doctor();
        d.setName(name);
        d.setSpecialization(specialization);
        d.setEmail(email);
        d.setPassword(passwordEncoder.encode(rawPassword));
        d.setAvailable(available);
        Set<Role> roles = new HashSet<>();
        roles.add(roleRepository.findByName("DOCTOR").orElseThrow());
        d.setRoles(roles);
        return doctorRepository.save(d);
    }

    public Optional<Doctor> findByEmail(String email) {
        return doctorRepository.findByEmail(email);
    }

    public Optional<Doctor> findById(Long id) {
        return doctorRepository.findById(id);
    }

    public Doctor updateDoctor(Long id, String name, String specialization, String email, String rawPassword, boolean available) {
        Doctor d = doctorRepository.findById(id).orElseThrow();
        // If email is changing, ensure it is not taken by another doctor or any patient
        if (!d.getEmail().equals(email)) {
            var docWithEmail = doctorRepository.findByEmail(email);
            if (docWithEmail.isPresent() && !docWithEmail.get().getId().equals(id)) {
                throw new IllegalArgumentException("Email already in use by another doctor.");
            }
            if (patientRepository.findByEmail(email).isPresent()) {
                throw new IllegalArgumentException("Email already in use by a patient.");
            }
        }
        d.setName(name);
        d.setSpecialization(specialization);
        d.setEmail(email);
        d.setAvailable(available);
        if (rawPassword != null && !rawPassword.isBlank()) {
            d.setPassword(passwordEncoder.encode(rawPassword));
        }
        return doctorRepository.save(d);
    }

    public void deleteDoctor(Long id) {
        doctorRepository.deleteById(id);
    }
}
