package kigali.clinic.rw.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.service.AppointmentService;

@RestController
// both the original singular path and the plural path used in the assignment work
@RequestMapping({"/api/appointment", "/api/appointments"})
public class AppointmentController {


    @Autowired
    private AppointmentService appointmentService;


    // CREATE
    @PostMapping(
            value = "/save",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> saveAppointment(
            @RequestBody Appointment appointment) {

        String message =
                appointmentService.saveAppointment(appointment);

        if (message.equals("Doctor is already booked on that date")) {
            return new ResponseEntity<>(
                    message,
                    HttpStatus.CONFLICT
            );
        }

        if (message.equals("Appointment date cannot be in the past")
                || message.equals("Appointment date is required")) {
            return new ResponseEntity<>(message, HttpStatus.BAD_REQUEST);
        }

        if (message.equals("Doctor not found")
                || message.equals("Patient not found")) {
            return new ResponseEntity<>(
                    message,
                    HttpStatus.NOT_FOUND
            );
        }

        return new ResponseEntity<>(
                message,
                HttpStatus.CREATED
        );
    }

    //READ ALL
    @GetMapping("/all")
    public ResponseEntity<?> getAllAppointments() {

        List<Appointment> appointments =
                appointmentService.getAllAppointments();

        return new ResponseEntity<>(
                appointments,
                HttpStatus.OK
        );
    }

    //READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<?> getOneAppointment(
            @PathVariable UUID id) {

        Optional<Appointment> appointment =
                appointmentService.getOneAppointment(id);

        if (appointment.isPresent()) {
            return new ResponseEntity<>(
                    appointment.get(),
                    HttpStatus.OK
            );
        }

        return new ResponseEntity<>(
                "Appointment not found",
                HttpStatus.NOT_FOUND
        );
    }

    //UPDATE
    @PutMapping(
            value = "/update",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updateAppointment(
            @RequestBody Appointment appointment) {

        String message =
                appointmentService.updateAppointment(appointment);

        if (message.equals("Appointment not found")) {
            return new ResponseEntity<>(
                    message,
                    HttpStatus.NOT_FOUND
            );
        }

        return new ResponseEntity<>(
                message,
                HttpStatus.OK
        );
    }

    //DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAppointment(
            @PathVariable UUID id) {

        String message =
                appointmentService.deleteAppointment(id);

        if (message.equals("Appointment not found")) {
            return new ResponseEntity<>(
                    message,
                    HttpStatus.NOT_FOUND
            );
        }

        if (message.equals("That appointment has prescriptions, delete them first")) {
            return new ResponseEntity<>(message, HttpStatus.CONFLICT);
        }

        return new ResponseEntity<>(
                message,
                HttpStatus.OK
        );
    }
     //pending appointments organised by date
    @GetMapping("/doctor/{doctorId}/pending")
    public ResponseEntity<?> getPendingAppointmentsByDoctor(
            @PathVariable UUID doctorId) {

        List<Appointment> appointments =
                appointmentService
                        .getPendingAppointmentsByDoctor(doctorId);

        return new ResponseEntity<>(
                appointments,
                HttpStatus.OK
        );
    }

    //Pending appointments whose date passed returned as Obj
    @GetMapping("/past-pending")
    public ResponseEntity<?> getPastPendingAppointments() {

        List<Object[]> appointments =
                appointmentService.getPastPendingAppointments();

        return new ResponseEntity<>(
                appointments,
                HttpStatus.OK
        );
    }

    //the number of appointments for each Doctor ordered from the Doctor with the most appointments to the least
    @GetMapping("/count-by-doctor")
    public ResponseEntity<?> countAppointmentsPerDoctor() {

        List<Object[]> result =
                appointmentService.countAppointmentsPerDoctor();

        return new ResponseEntity<>(
                result,
                HttpStatus.OK
        );
    }

    //Appointment for Doctors with the same specializzation
    @GetMapping("/specialization/{name}")
    public ResponseEntity<?> getAppointmentsBySpecialization(
            @PathVariable String name) {

        List<Appointment> appointments =
                appointmentService
                        .getAppointmentsBySpecialization(name);

        return new ResponseEntity<>(
                appointments,
                HttpStatus.OK
        );
    }


    //Pagination Query (bonus): /page?page=0&size=5&sort=appointmentDate,desc
    @GetMapping("/page")
    public ResponseEntity<?> getAppointments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "appointmentDate,asc") String sort) {

        String[] sortParts = sort.split(",");
        String sortField = sortParts[0].trim();
        Sort.Direction direction =
                (sortParts.length > 1 && sortParts[1].trim().equalsIgnoreCase("desc"))
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        Pageable pageable =
                PageRequest.of(page, size, Sort.by(direction, sortField));

        Page<Appointment> appointments =
                appointmentService.getAppointments(pageable);

        return new ResponseEntity<>(
                appointments,
                HttpStatus.OK
        );
    }

    // A2
    @GetMapping("/by-status")
    public ResponseEntity<?> getAppointmentsByStatus(
            @RequestParam AppointmentStatus status) {

        List<Appointment> appointments =
                appointmentService.getAppointmentsByStatus(status);

        return new ResponseEntity<>(
                appointments,
                HttpStatus.OK
        );
    }

    // A3
    @GetMapping("/between")
    public ResponseEntity<?> getAppointmentsBetween(
            @RequestParam String start,
            @RequestParam String end) {

        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);

        List<Appointment> appointments =
                appointmentService.getAppointmentsBetween(startDate, endDate);

        return new ResponseEntity<>(
                appointments,
                HttpStatus.OK
        );
    }

    // C1
    @GetMapping("/stats/by-status")
    public ResponseEntity<?> countAppointmentsByStatus() {

        List<Object[]> result =
                appointmentService.countAppointmentsByStatus();

        return new ResponseEntity<>(
                result,
                HttpStatus.OK
        );
    }

    // C4
    @PatchMapping("/cancel-day")
    public ResponseEntity<?> cancelDay(
            @RequestParam UUID doctorId,
            @RequestParam String date) {

        String message =
                appointmentService.cancelDay(doctorId, LocalDate.parse(date));

        return new ResponseEntity<>(
                message,
                HttpStatus.OK
        );
    }

    // Bonus: delete old cancellations
    @DeleteMapping("/cancelled-before")
    public ResponseEntity<?> deleteCancelledBefore(
            @RequestParam String date) {

        String message =
                appointmentService.deleteCancelledBefore(LocalDate.parse(date));

        return new ResponseEntity<>(
                message,
                HttpStatus.OK
        );
    }

    // B2
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable UUID id,
            @RequestParam AppointmentStatus status) {

        String message = appointmentService.updateStatus(id, status);

        if (message.equals("The appointment with that id does not exist")) {
            return new ResponseEntity<>(
                    message,
                    HttpStatus.NOT_FOUND
            );
        }

        if (message.contains("Cannot change status")) {
            return new ResponseEntity<>(
                    message,
                    HttpStatus.BAD_REQUEST
            );
        }

        return new ResponseEntity<>(
                message,
                HttpStatus.OK
        );
    }

    // B3
    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<?> rescheduleAppointment(
            @PathVariable UUID id,
            @RequestParam String newDate) {

        String message =
                appointmentService.rescheduleAppointment(id, LocalDate.parse(newDate));

        if (message.equals("The appointment with that id does not exist")) {
            return new ResponseEntity<>(
                    message,
                    HttpStatus.NOT_FOUND
            );
        }

        if (message.contains("cannot be rescheduled")
                || message.equals("Appointment date cannot be in the past")) {
            return new ResponseEntity<>(
                    message,
                    HttpStatus.BAD_REQUEST
            );
        }

        if (message.equals("Doctor is already booked on that date")) {
            return new ResponseEntity<>(
                    message,
                    HttpStatus.CONFLICT
            );
        }

        return new ResponseEntity<>(
                message,
                HttpStatus.OK
        );
    }

}