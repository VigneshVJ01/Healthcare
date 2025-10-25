package com.healthcare.repository;

import com.healthcare.model.Appointment;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.LocalDateTime;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctor(Doctor doctor);
    List<Appointment> findByPatient(Patient patient);

    boolean existsByDoctorAndDateTimeAndStatusIn(Doctor doctor, LocalDateTime dateTime, List<String> status);
    boolean existsByPatientAndDateTimeAndStatusIn(Patient patient, LocalDateTime dateTime, List<String> status);

    long countByDoctorAndStatus(Doctor doctor, String status);
    Optional<Appointment> findFirstByDoctorAndStatusAndDateTimeAfterOrderByDateTimeAsc(Doctor doctor, String status, LocalDateTime now);

    long countByPatientAndStatus(Patient patient, String status);
    Optional<Appointment> findFirstByPatientAndStatusAndDateTimeAfterOrderByDateTimeAsc(Patient patient, String status, LocalDateTime now);
}
