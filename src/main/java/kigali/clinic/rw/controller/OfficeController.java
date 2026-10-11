package kigali.clinic.rw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.service.OfficeService;
import java.util.List;

@RestController
// both the original singular path and the plural path used in the assignment work
@RequestMapping({"/api/office", "/api/offices"})
public class OfficeController {

    @Autowired
    private OfficeService officeService;

    @PostMapping(
            value = "/save",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> saveOffice(@RequestBody Office office) {

        String returnedMessage = officeService.saveOffice(office);

        if (returnedMessage.contains("already exists")) {
            return new ResponseEntity<>(
                    returnedMessage,
                    HttpStatus.BAD_REQUEST
            );
        }

        return new ResponseEntity<>(
                returnedMessage,
                HttpStatus.CREATED
        );
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllOffices(){

        List<Office> offices = officeService.getAllOffices();
        return new ResponseEntity<>(
                offices,
                HttpStatus.OK

        );
    }

    @GetMapping("/{officeNumber}")
    public ResponseEntity<?> getOneOffice(
            @PathVariable int officeNumber) {

        Optional<Office> office =
                officeService.getOneOffice(officeNumber);

        if (office.isPresent()) {
            return new ResponseEntity<>(
                    office.get(),
                    HttpStatus.OK
            );
        }

        return new ResponseEntity<>(
                "Office with number " + officeNumber + " not found",
                HttpStatus.NOT_FOUND
        );
    }

    @PutMapping(
            value = "/update",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updateOffice(
            @RequestBody Office office) {

        String message = officeService.updateOffice(office);

        if (message.contains("does not exist")) {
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

    @DeleteMapping("/{officeNumber}")
    public ResponseEntity<?> deleteOffice(
            @PathVariable int officeNumber) {

        String message =
                officeService.deleteOneOffice(officeNumber);

        if (message.contains("don't have")) {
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

    // C3
    @GetMapping("/busiest")
    public ResponseEntity<?> getBusiestOffice() {

        List<Object[]> result = officeService.getBusiestOffice();

        if (result.isEmpty()) {
            return new ResponseEntity<>(
                    "No appointments yet",
                    HttpStatus.OK
            );
        }

        return new ResponseEntity<>(
                result.get(0),
                HttpStatus.OK
        );
    }

    @GetMapping("/free")
    public ResponseEntity<?> getFreeOffices() {

        List<Office> offices = officeService.getFreeOffices();

        return new ResponseEntity<>(offices, HttpStatus.OK);
    }

}