package kigali.clinic.rw.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.service.PrescriptionService;

@RestController
@RequestMapping({"/api/prescription", "/api/prescriptions"})
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    // C1
    @PostMapping(
            value = "/save",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> savePrescription(
            @RequestParam UUID appointmentId,
            @RequestBody Prescription prescription) {

        String message =
                prescriptionService.savePrescription(appointmentId, prescription);

        if (message.equals("The appointment with that id does not exist")) {
            return new ResponseEntity<>(
                    message,
                    HttpStatus.NOT_FOUND
            );
        }

        if (message.equals("Prescriptions are only for COMPLETED appointments")) {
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

    // C2
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> getPrescriptionsOfAppointment(
            @PathVariable UUID appointmentId) {

        Optional<List<Prescription>> prescriptions =
                prescriptionService.getPrescriptionsOfAppointment(appointmentId);

        if (prescriptions.isEmpty()) {
            return new ResponseEntity<>(
                    "The appointment with that id does not exist",
                    HttpStatus.NOT_FOUND
            );
        }

        return new ResponseEntity<>(
                prescriptions.get(),
                HttpStatus.OK
        );
    }

    // C3
    @GetMapping("/patient/{ssNumber}")
    public ResponseEntity<?> getPrescriptionsOfPatient(
            @PathVariable String ssNumber) {

        List<Prescription> prescriptions =
                prescriptionService.getPrescriptionsOfPatient(ssNumber);

        return new ResponseEntity<>(
                prescriptions,
                HttpStatus.OK
        );
    }

    // C4
    @PutMapping(
            value = "/update/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updatePrescription(
            @PathVariable UUID id,
            @RequestBody Prescription prescription) {

        String message =
                prescriptionService.updatePrescription(id, prescription);

        if (message.equals("The prescription with that id does not exist")) {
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

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deletePrescription(
            @PathVariable UUID id) {

        String message = prescriptionService.deletePrescription(id);

        if (message.equals("The prescription with that id does not exist")) {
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

    // bonus
    @GetMapping("/stats/top-medicines")
    public ResponseEntity<?> getTopMedicines() {

        List<Object[]> medicines = prescriptionService.getTopMedicines();

        return new ResponseEntity<>(
                medicines,
                HttpStatus.OK
        );
    }
}
