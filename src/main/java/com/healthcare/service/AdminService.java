package com.healthcare.service;

import com.healthcare.model.Appointment;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final DoctorService doctorService;
    private final PatientService patientService;
    private final AppointmentService appointmentService;

    public AdminService(DoctorService doctorService,
                        PatientService patientService,
                        AppointmentService appointmentService) {
        this.doctorService = doctorService;
        this.patientService = patientService;
        this.appointmentService = appointmentService;
    }

    public List<Doctor> listDoctors() {
        return doctorService.findAll();
    }

    public List<Patient> listPatients() {
        return patientService.findAll();
    }

    public List<Appointment> listAppointments() {
        return appointmentService.listAll();
    }
}
