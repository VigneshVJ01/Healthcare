package com.healthcare.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.healthcare.service.AppointmentService;
import com.healthcare.service.DoctorService;
import com.healthcare.service.PatientService;
import com.healthcare.service.MailService;

@Controller
public class DoctorController {

    private final AppointmentService appointmentService;
    private final DoctorService doctorService;
    private final PatientService patientService;
    private final MailService mailService;

    public DoctorController(AppointmentService appointmentService,
                            DoctorService doctorService,
                            PatientService patientService,
                            MailService mailService) {
        this.appointmentService = appointmentService;
        this.doctorService = doctorService;
        this.patientService = patientService;
        this.mailService = mailService;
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

    @PostMapping("/doctor/appointments/{id}/accept")
    public String acceptAppointment(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        var doctor = doctorService.findByEmail(auth.getName()).orElseThrow();
        var updated = appointmentService.accept(id, doctor.getId());
        var p = updated.getPatient();
        var subject = "Appointment Scheduled";
        var body = "Dear " + p.getName() + ",\n\nYour appointment has been scheduled.\nDate/Time: " + updated.getDateTime() +
                "\nDoctor: " + doctor.getName() +
                "\n\nPlease be on time.\n\nRegards,\nMediConnect";
        mailService.send(p.getEmail(), subject, body);
        ra.addFlashAttribute("notice", "Accepted and email sent to " + p.getEmail());
        return "redirect:/doctor/my-appointments";
    }

    @PostMapping("/doctor/appointments/{id}/reject")
    public String rejectAppointment(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        var doctor = doctorService.findByEmail(auth.getName()).orElseThrow();
        var updated = appointmentService.reject(id, doctor.getId());
        var p = updated.getPatient();
        var subject = "Appointment Rejected";
        var body = "Dear " + p.getName() + ",\n\nYour appointment request has been rejected. Please try again later.\n\nRegards,\nMediConnect";
        mailService.send(p.getEmail(), subject, body);
        ra.addFlashAttribute("notice", "Rejected and email sent to " + p.getEmail());
        return "redirect:/doctor/my-appointments";
    }

    @PostMapping("/doctor/appointments/{id}/prescription")
    public String sendPrescription(@PathVariable Long id,
                                   @RequestParam String prescription,
                                   Authentication auth,
                                   RedirectAttributes ra) {
        var doctor = doctorService.findByEmail(auth.getName()).orElseThrow();
        var appt = appointmentService.listByDoctorId(doctor.getId()).stream().filter(a -> a.getId().equals(id)).findFirst().orElse(null);
        if (appt != null) {
            var p = appt.getPatient();
            var subject = "Prescription from Dr. " + doctor.getName();
            var body = "Dear " + p.getName() + ":\n\n" + prescription + "\n\nRegards,\n" + doctor.getName();
            mailService.send(p.getEmail(), subject, body);
            ra.addFlashAttribute("notice", "Prescription sent to " + p.getEmail());
        }
        return "redirect:/doctor/my-appointments";
    }

    @GetMapping("/doctor/patient-details/{patientId}")
    public String patientDetails(@PathVariable Long patientId, Model model) {
        var patient = patientService.findAll().stream().filter(p -> p.getId().equals(patientId)).findFirst().orElse(null);
        model.addAttribute("patient", patient);
        return "doctor/patient-details";
    }

    @GetMapping("/doctor/profile")
    public String profile(Authentication auth, Model model) {
        var doctor = doctorService.findByEmail(auth.getName()).orElse(null);
        model.addAttribute("doctor", doctor);
        return "doctor/profile";
    }

    @PostMapping("/doctor/profile")
    public String updateProfile(@RequestParam String name,
                                @RequestParam String specialization,
                                @RequestParam String email,
                                @RequestParam(required = false, name = "password") String newPassword,
                                Authentication auth,
                                RedirectAttributes ra) {
        var current = doctorService.findByEmail(auth.getName()).orElseThrow();
        doctorService.updateDoctor(current.getId(), name, specialization, email, newPassword, current.isAvailable());
        ra.addFlashAttribute("notice", "Profile updated successfully");
        return "redirect:/doctor/profile";
    }
}
