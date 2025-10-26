package com.healthcare.service;

import com.healthcare.model.Admin;
import com.healthcare.model.Patient;
import com.healthcare.model.Role;
import com.healthcare.repository.AdminRepository;
import com.healthcare.repository.PatientRepository;
import com.healthcare.repository.RoleRepository;
import com.healthcare.repository.DoctorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class AuthService {

    private final AdminRepository adminRepository;
    private final PatientRepository patientRepository;
    private final RoleRepository roleRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AdminRepository adminRepository,
                       PatientRepository patientRepository,
                       RoleRepository roleRepository,
                       DoctorRepository doctorRepository,
                       PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.patientRepository = patientRepository;
        this.roleRepository = roleRepository;
        this.doctorRepository = doctorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void ensureBaseRoles() {
        roleRepository.findByName("ADMIN").orElseGet(() -> roleRepository.save(new Role("ADMIN")));
        roleRepository.findByName("DOCTOR").orElseGet(() -> roleRepository.save(new Role("DOCTOR")));
        roleRepository.findByName("PATIENT").orElseGet(() -> roleRepository.save(new Role("PATIENT")));
    }

    public Admin ensureDefaultAdmin(String name, String email, String rawPassword) {
        return adminRepository.findByEmail(email).map(existing -> {
            // Update password to requested value
            existing.setPassword(passwordEncoder.encode(rawPassword));
            return adminRepository.save(existing);
        }).orElseGet(() -> {
            Admin a = new Admin();
            a.setName(name);
            a.setEmail(email);
            a.setPassword(passwordEncoder.encode(rawPassword));
            Set<Role> roles = new HashSet<>();
            roles.add(roleRepository.findByName("ADMIN").orElseThrow());
            a.setRoles(roles);
            return adminRepository.save(a);
        });
    }

    public Patient registerPatient(String name, Integer age, String contact, String email, String rawPassword) {
        // Prevent duplicate emails across Patients and Doctors
        var existing = patientRepository.findByEmail(email);
        if (existing.isPresent()) return existing.get();
        if (doctorRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already in use by a doctor.");
        }
        Patient p = new Patient();
        p.setName(name);
        p.setAge(age);
        p.setContact(contact);
        p.setEmail(email);
        p.setPassword(passwordEncoder.encode(rawPassword));
        Set<Role> roles = new HashSet<>();
        roles.add(roleRepository.findByName("PATIENT").orElseThrow());
        p.setRoles(roles);
        return patientRepository.save(p);
    }
}
