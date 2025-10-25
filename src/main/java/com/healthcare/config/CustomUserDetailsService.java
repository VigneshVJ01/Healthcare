package com.healthcare.config;

import com.healthcare.model.Admin;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import com.healthcare.model.Role;
import com.healthcare.repository.AdminRepository;
import com.healthcare.repository.DoctorRepository;
import com.healthcare.repository.PatientRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public CustomUserDetailsService(AdminRepository adminRepository,
                                    DoctorRepository doctorRepository,
                                    PatientRepository patientRepository) {
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Admin admin = adminRepository.findByEmail(email).orElse(null);
        if (admin != null) {
            return buildUser(admin.getEmail(), admin.getPassword(), admin.getRoles());
        }
        Doctor doctor = doctorRepository.findByEmail(email).orElse(null);
        if (doctor != null) {
            return buildUser(doctor.getEmail(), doctor.getPassword(), doctor.getRoles());
        }
        Patient patient = patientRepository.findByEmail(email).orElse(null);
        if (patient != null) {
            return buildUser(patient.getEmail(), patient.getPassword(), patient.getRoles());
        }
        throw new UsernameNotFoundException("User not found with email: " + email);
    }

    private UserDetails buildUser(String email, String password, Set<Role> roles) {
        var authorities = roles.stream()
                .map(Role::getName)
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                .collect(Collectors.toSet());
        return User.withUsername(email).password(password).authorities(authorities).build();
    }
}
