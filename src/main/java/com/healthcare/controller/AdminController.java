package com.healthcare.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.healthcare.service.DoctorService;
import com.healthcare.service.PatientService;
import com.healthcare.service.AppointmentService;

@Controller
public class AdminController {

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("page", "admin");
        model.addAttribute("doctorCount", doctorService.findAll().size());
        model.addAttribute("patientCount", patientService.findAll().size());
        model.addAttribute("appointmentCount", appointmentService.listAll().size());
        return "admin/dashboard";
    }

    private final DoctorService doctorService;
    private final PatientService patientService;
    private final AppointmentService appointmentService;

    public AdminController(DoctorService doctorService,
                           PatientService patientService,
                           AppointmentService appointmentService) {
        this.doctorService = doctorService;
        this.patientService = patientService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/admin/add-doctor")
    public String addDoctorForm(Model model) {
        model.addAttribute("page", "admin");
        return "admin/add-doctor";
    }

    @GetMapping("/admin/view-doctors")
    public String viewDoctors(Model model) {
        model.addAttribute("page", "admin");
        model.addAttribute("doctors", doctorService.findAll());
        return "admin/view-doctors";
    }

    @GetMapping("/admin/view-patients")
    public String viewPatients(Model model) {
        model.addAttribute("page", "admin");
        model.addAttribute("patients", patientService.findAll());
        return "admin/view-patients";
    }

    @GetMapping("/admin/view-appointments")
    public String viewAppointments(Model model) {
        model.addAttribute("page", "admin");
        model.addAttribute("appointments", appointmentService.listAll());
        return "admin/view-appointments";
    }

    @PostMapping("/admin/add-doctor")
    public String handleAddDoctor(@RequestParam String name,
                                  @RequestParam String specialization,
                                  @RequestParam String email,
                                  @RequestParam String password,
                                  @RequestParam(defaultValue = "true") boolean available,
                                  RedirectAttributes ra) {
        try {
            doctorService.createDoctor(name, specialization, email, password, available);
            return "redirect:/admin/view-doctors";
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/add-doctor";
        }
    }

    @PostMapping("/admin/doctors/{id}/update")
    public String updateDoctor(@PathVariable Long id,
                               @RequestParam String name,
                               @RequestParam String specialization,
                               @RequestParam String email,
                               @RequestParam(required = false) String password,
                               @RequestParam(defaultValue = "true") boolean available,
                               RedirectAttributes ra) {
        try {
            doctorService.updateDoctor(id, name, specialization, email, password, available);
            return "redirect:/admin/view-doctors";
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/view-doctors";
        }
    }

    @PostMapping("/admin/doctors/{id}/delete")
    public String deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
        return "redirect:/admin/view-doctors";
    }
}

