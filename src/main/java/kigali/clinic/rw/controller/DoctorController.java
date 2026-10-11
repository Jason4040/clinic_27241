package kigali.clinic.rw.controller;

import kigali.clinic.rw.domain.Appointment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.service.DoctorService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
// both the original singular path and the plural path used in the assignment work
@RequestMapping({"/api/doctor", "/api/doctors"})
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @PostMapping(
            value = "/save",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> saveDoctor(
            @RequestBody Doctor doctor) {

        String message =
                doctorService.saveDoctor    (doctor);
        if (message.contains("already exists")
                || message.contains("already assigned")
                || message.contains("does not exist")) {

            return new ResponseEntity<>(
                    message,
                    HttpStatus.BAD_REQUEST
            );
        }

        return new ResponseEntity<>(
                message,
                HttpStatus.CREATED
        );
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllDoctors() {

        List<Doctor> doctors =
                doctorService.getAllDoctors();

        return new ResponseEntity<>(
                doctors,
                HttpStatus.OK
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getOneDoctor(
            @PathVariable UUID id) {

        Optional<Doctor> doctor =
                doctorService.getOneDoctor(id);

        if (doctor.isPresent()) {

            return new ResponseEntity<>(
                    doctor.get(),
                    HttpStatus.OK
            );

        }

        return new ResponseEntity<>(
                "Doctor not found",
                HttpStatus.NOT_FOUND
        );
    }

    //update

    @PutMapping(
            value = "/update",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updateDoctor(
            @RequestBody Doctor doctor) {

        String message =
                doctorService.updateDoctor(doctor);

        if (message.equals("Doctor not found")) {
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

    //delete
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDoctor(
            @PathVariable UUID id) {

        String message =
                doctorService.deleteDoctor(id);

        if (message.equals("Doctor not found")) {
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

    // B1
    @GetMapping("/by-specialization")
    public ResponseEntity<?> getDoctorsBySpecialization(
            @RequestParam String name) {

        List<Doctor> doctors =
                doctorService.getDoctorsBySpecialization(name);

        return new ResponseEntity<>(
                doctors,
                HttpStatus.OK
        );
    }

    // B2
    @GetMapping("/without-office")
    public ResponseEntity<?> getDoctorsWithoutOffice() {

        List<Doctor> doctors =
                doctorService.getDoctorsWithoutOffice();

        return new ResponseEntity<>(
                doctors,
                HttpStatus.OK
        );
    }

    // A1
    @PutMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> addSpecialization(
            @PathVariable UUID doctorId,
            @PathVariable UUID specializationId) {

        String message =
                doctorService.addSpecialization(doctorId, specializationId);

        if (message.equals("The doctor with that id does not exist")
                || message.equals("That specialization does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }

        if (message.equals("The doctor already has that specialization")) {
            return new ResponseEntity<>(message, HttpStatus.CONFLICT);
        }

        return new ResponseEntity<>(message, HttpStatus.OK);
    }

    // A2
    @DeleteMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> removeSpecialization(
            @PathVariable UUID doctorId,
            @PathVariable UUID specializationId) {

        String message =
                doctorService.removeSpecialization(doctorId, specializationId);

        if (message.equals("The doctor with that id does not exist")
                || message.equals("That specialization does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }

        if (message.equals("The doctor does not have that specialization")) {
            return new ResponseEntity<>(message, HttpStatus.CONFLICT);
        }

        return new ResponseEntity<>(message, HttpStatus.OK);
    }

    // A4
    @PatchMapping("/{doctorId}/office")
    public ResponseEntity<?> changeOffice(
            @PathVariable UUID doctorId,
            @RequestParam int officeNumber) {

        String message = doctorService.changeOffice(doctorId, officeNumber);

        if (message.equals("The doctor with that id does not exist")
                || message.equals("The office with that office number does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }

        if (message.equals("That office is taken by other doctor")) {
            return new ResponseEntity<>(message, HttpStatus.CONFLICT);
        }

        return new ResponseEntity<>(message, HttpStatus.OK);
    }

    // D1
    @GetMapping("/{doctorId}/agenda")
    public ResponseEntity<?> getAgenda(
            @PathVariable UUID doctorId,
            @RequestParam String date) {

        Optional<List<Appointment>> agenda =
                doctorService.getAgenda(doctorId, LocalDate.parse(date));

        if (agenda.isEmpty()) {
            return new ResponseEntity<>(
                    "The doctor with that id does not exist",
                    HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(agenda.get(), HttpStatus.OK);
    }

    // D3
    @GetMapping("/search")
    public ResponseEntity<?> searchDoctors(@RequestParam String name) {

        List<Doctor> doctors = doctorService.searchDoctors(name);

        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }

    // bonus
    @GetMapping("/workload")
    public ResponseEntity<?> getWorkload(
            @RequestParam String start,
            @RequestParam String end) {

        List<Object[]> workload = doctorService.getWorkload(
                LocalDate.parse(start), LocalDate.parse(end));

        return new ResponseEntity<>(workload, HttpStatus.OK);
    }

}