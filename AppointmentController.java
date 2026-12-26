
package hospital_management.controller;

import hospital_management.entity.Appointment;
import hospital_management.repository.AppointmentRepository;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {

    private final AppointmentRepository repository;

    public AppointmentController(AppointmentRepository repository) {
        this.repository = repository;
    }

    // BOOK APPOINTMENT
    @PostMapping
    public Appointment bookAppointment(@RequestBody Appointment appointment) {
        if (appointment.getStatus() == null ||
                appointment.getStatus().isBlank()) {
            appointment.setStatus("Pending");
        }
        return repository.save(appointment);
    }

    // GET ALL APPOINTMENTS
    @GetMapping
    public List<Appointment> getAllAppointments() {
        return repository.findAll();
    }

    // UPDATE APPOINTMENT STATUS
    @PutMapping("/{id}/status")
    public Appointment updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        Appointment appointment = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found"));

        if (!status.equals("Pending")
                && !status.equals("Approved")
                && !status.equals("Rejected")) {
            throw new IllegalArgumentException("Invalid status");
        }

        appointment.setStatus(status);
        return repository.save(appointment);
    }

    // CANCEL APPOINTMENT
    @PutMapping("/{id}/cancel")
    public Appointment cancelAppointment(@PathVariable Long id) {
        Appointment appointment = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found"));

        if ("Cancelled".equals(appointment.getStatus())) {
            throw new IllegalArgumentException(
                    "Appointment is already cancelled");
        }

        appointment.setStatus("Cancelled");
        return repository.save(appointment);
    }

    // RESCHEDULE APPOINTMENT
    @PutMapping("/{id}/reschedule")
    public Appointment rescheduleAppointment(
            @PathVariable Long id,
            @RequestBody Appointment updatedAppointment) {

        Appointment appointment = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found"));

        if ("Cancelled".equals(appointment.getStatus())
                || "Rejected".equals(appointment.getStatus())) {
            throw new IllegalArgumentException(
                    "This appointment cannot be rescheduled");
        }

        if (updatedAppointment.getAppointmentDate() == null
                || updatedAppointment.getAppointmentTime() == null) {
            throw new IllegalArgumentException(
                    "Date and time are required");
        }

        appointment.setAppointmentDate(
                updatedAppointment.getAppointmentDate());

        appointment.setAppointmentTime(
                updatedAppointment.getAppointmentTime());

        appointment.setStatus("Pending");

        return repository.save(appointment);
    }
}
