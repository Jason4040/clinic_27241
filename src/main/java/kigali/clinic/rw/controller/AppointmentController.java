package kigali.clinic.rw.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import kigali.clinic.rw.domain.AppointmentStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.service.AppointmentService;

@RestController
@RequestMapping("/api/appointment")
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

    //EAD ONE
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


    //Pagination Querry
    @GetMapping("/page")
    public ResponseEntity<?> getAppointments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Appointment> appointments =
                appointmentService.getAppointments(
                        page,
                        size
                );

        return new ResponseEntity<>(
                appointments,
                HttpStatus.OK
        );
    }

    @GetMapping("/between")
    public ResponseEntity<?> getAppointmentsBetween(
            @RequestParam String start,
            @RequestParam String end) {

        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);

        List<Appointment> appointments =
                appointmentService.getAppointmentsBetween(
                        startDate,
                        endDate
                );

        return new ResponseEntity<>(
                appointments,
                HttpStatus.OK
        );
    }


}