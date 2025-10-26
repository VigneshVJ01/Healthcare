package com.healthcare.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;

@Controller
public class PatientController {

    @GetMapping("/patient/dashboard")
    public String dashboard() {
        return "patient/dashboard";
    }
    

    private final com.healthcare.service.PatientService patientService;
    private final com.healthcare.service.DoctorService doctorService;
    private final com.healthcare.service.AppointmentService appointmentService;

    public PatientController(com.healthcare.service.PatientService patientService,
                             com.healthcare.service.DoctorService doctorService,
                             com.healthcare.service.AppointmentService appointmentService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }
    
    @GetMapping("/patient/book-appointment")
    public String bookAppointmentPage(Model model) {
        var availableDoctors = doctorService.findAll().stream()
                .filter(com.healthcare.model.Doctor::isAvailable)
                .collect(java.util.stream.Collectors.toList());
        model.addAttribute("doctors", availableDoctors);
        return "patient/book-appointment";
    }

    @PostMapping("/patient/book-appointment")
    public String handleBookAppointment(Authentication auth,
                                        @RequestParam Long doctorId,
                                        @RequestParam String date,
                                        @RequestParam String time,
                                        @RequestParam(required = false) String reason) {
        var patient = patientService.findByEmail(auth.getName()).orElseThrow();
        java.time.LocalDateTime dt = java.time.LocalDateTime.parse(date + "T" + time);
        String normalizedReason = (reason == null || reason.isBlank()) ? null : reason;
        appointmentService.request(patient.getId(), doctorId, dt, normalizedReason);
        return "redirect:/patient/my-appointments";
    }

    @GetMapping("/patient/my-appointments")
    public String myAppointments(Authentication auth, Model model) {
        var patient = patientService.findByEmail(auth.getName()).orElseThrow();
        model.addAttribute("appointments", appointmentService.listByPatientId(patient.getId()));
        return "patient/my-appointments";
    }

}
