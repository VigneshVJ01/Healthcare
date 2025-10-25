package com.healthcare.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;

import com.healthcare.service.AppointmentService;
import com.healthcare.service.DoctorService;
import com.healthcare.service.PatientService;

@Controller
public class DoctorController {

    private final AppointmentService appointmentService;
    private final DoctorService doctorService;
    private final PatientService patientService;

    public DoctorController(AppointmentService appointmentService,
                            DoctorService doctorService,
                            PatientService patientService) {
        this.appointmentService = appointmentService;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    @GetMapping("/doctor/dashboard")
    public String dashboard(Authentication auth, Model model) {
        var doctor = doctorService.findByEmail(auth.getName()).orElse(null);
        if (doctor != null) {
            long requestCount = appointmentService.countRequestedByDoctorId(doctor.getId());
            model.addAttribute("requestCount", requestCount);
            var next = appointmentService.nextAcceptedForDoctor(doctor.getId());
            next.ifPresent(a -> model.addAttribute("nextAppointment", a));
        }
        return "doctor/dashboard";
    }

    @GetMapping("/doctor/my-appointments")
    public String myAppointments(Authentication auth, Model model) {
        var doctorOpt = doctorService.findByEmail(auth.getName());
        if (doctorOpt.isEmpty()) return "redirect:/login";
        var doctor = doctorOpt.get();
        long requestCount = appointmentService.countRequestedByDoctorId(doctor.getId());
        model.addAttribute("requestCount", requestCount);
        model.addAttribute("appointments", appointmentService.listByDoctorId(doctor.getId()));
        return "doctor/my-appointments";
    }

    @GetMapping("/doctor/patient-details/{patientId}")
    public String patientDetails(@PathVariable Long patientId, Model model) {
        var patient = patientService.findAll().stream().filter(p -> p.getId().equals(patientId)).findFirst().orElse(null);
        model.addAttribute("patient", patient);
        return "doctor/patient-details";
    }

    @GetMapping("/doctor/profile")
    public String profile() {
        return "doctor/profile";
    }

    @PostMapping("/doctor/appointments/{appointmentId}/accept")
    public String accept(@PathVariable Long appointmentId, Authentication auth) {
        var doctor = doctorService.findByEmail(auth.getName()).orElseThrow();
        appointmentService.accept(appointmentId, doctor.getId());
        return "redirect:/doctor/my-appointments";
    }

    @PostMapping("/doctor/appointments/{appointmentId}/reject")
    public String reject(@PathVariable Long appointmentId, Authentication auth) {
        var doctor = doctorService.findByEmail(auth.getName()).orElseThrow();
        appointmentService.reject(appointmentId, doctor.getId());
        return "redirect:/doctor/my-appointments";
    }
}
