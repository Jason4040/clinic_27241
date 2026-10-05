package kigali.clinic.rw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.service.DoctorService;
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

}