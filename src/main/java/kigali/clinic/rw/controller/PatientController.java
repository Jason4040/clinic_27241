package kigali.clinic.rw.controller;

import kigali.clinic.rw.domain.Appointment;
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
// both the original singular path and the plural path used in the assignment work
@RequestMapping({"/api/patient", "/api/patients"})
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

        if (message.contains("already exists")) {
            return new ResponseEntity<>(message, HttpStatus.BAD_REQUEST);
        }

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

    // A1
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

    // B4
    @GetMapping("/of-doctor/{doctorId}")
    public ResponseEntity<?> getPatientsOfDoctor(
            @PathVariable UUID doctorId) {

        Optional<List<Patient>> patients =
                patientService.getPatientsOfDoctor(doctorId);

        if (patients.isEmpty()) {
            return new ResponseEntity<>(
                    "The doctor with that id does not exist",
                    HttpStatus.NOT_FOUND
            );
        }

        return new ResponseEntity<>(
                patients.get(),
                HttpStatus.OK
        );
    }

    // C2
    @GetMapping("/frequent")
    public ResponseEntity<?> getFrequentPatients(
            @RequestParam long min) {

        List<Patient> patients =
                patientService.getFrequentPatients(min);

        return new ResponseEntity<>(
                patients,
                HttpStatus.OK
        );
    }

    // D2
    @GetMapping("/{ssNumber}/upcoming")
    public ResponseEntity<?> getUpcomingAppointments(
            @PathVariable String ssNumber) {

        Optional<List<Appointment>> appointments =
                patientService.getUpcomingAppointments(ssNumber);

        if (appointments.isEmpty()) {
            return new ResponseEntity<>(
                    "That patient with that ssnumber does not exist",
                    HttpStatus.NOT_FOUND
            );
        }

        return new ResponseEntity<>(
                appointments.get(),
                HttpStatus.OK
        );
    }

}