package com.healthcare.service;

import com.healthcare.model.Doctor;
import com.healthcare.model.Role;
import com.healthcare.repository.DoctorRepository;
import com.healthcare.repository.RoleRepository;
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
    private final PasswordEncoder passwordEncoder;

    public DoctorService(DoctorRepository doctorRepository,
                         RoleRepository roleRepository,
                         PasswordEncoder passwordEncoder) {
        this.doctorRepository = doctorRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Doctor> findAll() {
        return doctorRepository.findAll();
    }

    public Doctor createDoctor(String name, String specialization, String email, String rawPassword) {
        Doctor d = new Doctor();
        d.setName(name);
        d.setSpecialization(specialization);
        d.setEmail(email);
        d.setPassword(passwordEncoder.encode(rawPassword));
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

     public Doctor updateDoctor(Long id, String name, String specialization, String email, String rawPassword) {
         Doctor d = doctorRepository.findById(id).orElseThrow();
         d.setName(name);
         d.setSpecialization(specialization);
         d.setEmail(email);
         if (rawPassword != null && !rawPassword.isBlank()) {
             d.setPassword(passwordEncoder.encode(rawPassword));
         }
         return doctorRepository.save(d);
     }

     public void deleteDoctor(Long id) {
         doctorRepository.deleteById(id);
     }
}

