package kigali.clinic.rw.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.service.SpecializationService;

@RestController
// both the original singular path and the plural path used in the assignment work
@RequestMapping({"/api/specialization", "/api/specializations"})
public class SpecializationController {

    @Autowired
    private SpecializationService specializationService;

    // CREATE
    @PostMapping(
            value = "/save",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> saveSpecialization(
            @RequestBody Specialization specialization) {

        String message =
                specializationService.saveSpecialization(
                        specialization
                );

        if (message.contains("already exists")) {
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

    // READ ALL
    @GetMapping("/all")
    public ResponseEntity<?> getAllSpecializations() {

        List<Specialization> specializations =
                specializationService
                        .getAllSpecializations();

        return new ResponseEntity<>(
                specializations,
                HttpStatus.OK
        );
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<?> getOneSpecialization(
            @PathVariable UUID id) {

        Optional<Specialization> specialization =
                specializationService
                        .getOneSpecialization(id);

        if (specialization.isPresent()) {
            return new ResponseEntity<>(
                    specialization.get(),
                    HttpStatus.OK
            );
        }

        return new ResponseEntity<>(
                "Specialization not found",
                HttpStatus.NOT_FOUND
        );
    }

    // UPDATE
    @PutMapping(
            value = "/update",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updateSpecialization(
            @RequestBody Specialization specialization) {

        String message =
                specializationService
                        .updateSpecialization(specialization);

        if (message.equals("Specialization not found")) {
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

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSpecialization(
            @PathVariable UUID id) {

        String message =
                specializationService
                        .deleteSpecialization(id);

        if (message.equals("Specialization not found")) {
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

    //Doctor assigning starts here

    @PostMapping("/{specializationId}/doctor/{doctorId}")
    public ResponseEntity<?> addDoctorToSpecialization(
            @PathVariable UUID specializationId,
            @PathVariable UUID doctorId) {

        String message =
                specializationService.addDoctorToSpecialization(
                        specializationId,
                        doctorId
                );

        if (message.equals("Specialization not found")
                || message.equals("Doctor not found")
                || message.contains("already assigned")) {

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
    @GetMapping("/unused")
    public ResponseEntity<?> getUnusedSpecializations() {

        List<Specialization> specializations =
                specializationService.getUnusedSpecializations();

        return new ResponseEntity<>(
                specializations,
                HttpStatus.OK
        );
    }

}