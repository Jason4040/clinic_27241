package kigali.clinic.rw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.service.PatientService;

import java.util.List;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @PostMapping(
            value = "/save",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> savePatient(
            @RequestBody Patient patient) {

        String message = patientService.savePatient(patient);

        return new ResponseEntity<>(
                message,
                HttpStatus.CREATED
        );
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllPatients() {
        List<Patient> patients =
                patientService.getAllPatients();
        return new ResponseEntity<>(
                patients,
                HttpStatus.OK
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOnePatient(
            @PathVariable UUID id) {

        Optional<Patient> patient =
                patientService.getOnePatient(id);

        if (patient.isPresent()) {

            return new ResponseEntity<>(
                    patient.get(),
                    HttpStatus.OK
            );
        }

        return new ResponseEntity<>(
                "Patient not found",
                HttpStatus.NOT_FOUND
        );
    }

    @PutMapping(
            value = "/update",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updatePatient(
            @RequestBody Patient patient) {

        String message =
                patientService.updatePatient(patient);

        if (message.equals("Patient not found")) {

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

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePatient(
            @PathVariable UUID id) {

        String message =
                patientService.deletePatient(id);

        if (message.equals("Patient not found")) {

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

    @GetMapping("/by-last-name")
    public ResponseEntity<?> getPatientsByLastName(
            @RequestParam String lastName) {

        List<Patient> patients =
                patientService.getPatientsByLastName(lastName);

        return new ResponseEntity<>(
                patients,
                HttpStatus.OK
        );
    }

}