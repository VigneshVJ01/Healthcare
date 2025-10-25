package com.healthcare.service;

import com.healthcare.model.Appointment;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import com.healthcare.repository.AppointmentRepository;
import com.healthcare.repository.DoctorRepository;
import com.healthcare.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Arrays;
import java.util.Optional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository,
                              PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    public List<Appointment> listByDoctorId(Long doctorId) {
        Doctor d = doctorRepository.findById(doctorId).orElseThrow();
        return appointmentRepository.findByDoctor(d);
    }

    public List<Appointment> listByPatientId(Long patientId) {
        Patient p = patientRepository.findById(patientId).orElseThrow();
        return appointmentRepository.findByPatient(p);
    }

    public List<Appointment> listAll() {
        return appointmentRepository.findAll();
    }

    public Appointment request(Long patientId, Long doctorId, LocalDateTime dateTime, String reason) {
        Doctor d = doctorRepository.findById(doctorId).orElseThrow();
        Patient p = patientRepository.findById(patientId).orElseThrow();

        // Conflict check for doctor and patient at the same dateTime
        List<String> busyStatuses = Arrays.asList("REQUESTED", "ACCEPTED", "BOOKED");
        boolean doctorBusy = appointmentRepository.existsByDoctorAndDateTimeAndStatusIn(d, dateTime, busyStatuses);
        boolean patientBusy = appointmentRepository.existsByPatientAndDateTimeAndStatusIn(p, dateTime, busyStatuses);
        if (doctorBusy || patientBusy) {
            throw new IllegalStateException("Time slot is not available.");
        }

        Appointment a = new Appointment();
        a.setDoctor(d);
        a.setPatient(p);
        a.setDateTime(dateTime);
        a.setStatus("REQUESTED");
        a.setReason(reason);
        return appointmentRepository.save(a);
    }

    public Appointment accept(Long appointmentId, Long doctorId) {
        Appointment a = appointmentRepository.findById(appointmentId).orElseThrow();
        if (!a.getDoctor().getId().equals(doctorId)) throw new IllegalArgumentException("Not your appointment");
        a.setStatus("ACCEPTED");
        return appointmentRepository.save(a);
    }

    public Appointment reject(Long appointmentId, Long doctorId) {
        Appointment a = appointmentRepository.findById(appointmentId).orElseThrow();
        if (!a.getDoctor().getId().equals(doctorId)) throw new IllegalArgumentException("Not your appointment");
        a.setStatus("REJECTED");
        return appointmentRepository.save(a);
    }

    public long countRequestedByDoctorId(Long doctorId) {
        Doctor d = doctorRepository.findById(doctorId).orElseThrow();
        return appointmentRepository.countByDoctorAndStatus(d, "REQUESTED");
    }

    public Optional<Appointment> nextAcceptedForDoctor(Long doctorId) {
        Doctor d = doctorRepository.findById(doctorId).orElseThrow();
        return appointmentRepository.findFirstByDoctorAndStatusAndDateTimeAfterOrderByDateTimeAsc(
                d, "ACCEPTED", LocalDateTime.now()
        );
    }

    public long countRequestedByPatientId(Long patientId) {
        Patient p = patientRepository.findById(patientId).orElseThrow();
        return appointmentRepository.countByPatientAndStatus(p, "REQUESTED");
    }

    public Optional<Appointment> nextAcceptedForPatient(Long patientId) {
        Patient p = patientRepository.findById(patientId).orElseThrow();
        return appointmentRepository.findFirstByPatientAndStatusAndDateTimeAfterOrderByDateTimeAsc(
                p, "ACCEPTED", LocalDateTime.now()
        );
    }
}
