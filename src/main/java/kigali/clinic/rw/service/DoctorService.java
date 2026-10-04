package kigali.clinic.rw.service;

import kigali.clinic.rw.repository.OfficeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.repository.DoctorRepository;
import java.util.Optional;
import java.util.List;
import java.util.UUID;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private OfficeRepository officeRepo;

    public String saveDoctor(Doctor doctor) {

        // Check duplicate doctor
        Optional<Doctor> existingDoctor =
                doctorRepo.findByFirstNameAndLastNameAndDateOfBirth(
                        doctor.getFirstName(),
                        doctor.getLastName(),
                        doctor.getDateOfBirth()
                );

        if (existingDoctor.isPresent()) {
            return "Doctor already exists";
        }

        // Doctor must have an office
        if (doctor.getOffice() == null) {
            return "Doctor must be assigned to an office";
        }

        // Get the office number sent from Postman
        int officeNumber =
                doctor.getOffice().getOfficeNumber();

        // Find the REAL office from database
        Optional<Office> office =
                officeRepo.findByOfficeNumber(officeNumber);

        // Office doesn't exist
        if (office.isEmpty()) {
            return "Office with number "
                    + officeNumber
                    + " does not exist";
        }

        // Check whether office is already assigned
        if (doctorRepo.existsByOffice(office.get())) {
            return "Office with number "
                    + officeNumber
                    + " is already assigned to another doctor";
        }

        // Attach the real database Office to Doctor
        doctor.setOffice(office.get());

        // Save doctor
        doctorRepo.save(doctor);

        return "Doctor saved successfully";
    }

    //Read
    public List<Doctor> getAllDoctors() {
        return doctorRepo.findAll();
    }

    //getting one doctor by Id
    public Optional<Doctor> getOneDoctor(UUID id) {

        return doctorRepo.findById(id);
    }
    public String updateDoctor(Doctor doctor) {

        Optional<Doctor> existingDoctor =
                doctorRepo.findById(doctor.getId());

        if (existingDoctor.isEmpty()) {
            return "Doctor not found";
        }

        Optional<Doctor> duplicateDoctor =
                doctorRepo.findByFirstNameAndLastNameAndDateOfBirth(
                        doctor.getFirstName(),
                        doctor.getLastName(),
                        doctor.getDateOfBirth()
                );

        if (duplicateDoctor.isPresent()
                && !duplicateDoctor.get().getId().equals(doctor.getId())) {

            return "Another doctor with the same name and date of birth already exists";
        }

        Doctor doctorToUpdate = existingDoctor.get();

        doctorToUpdate.setFirstName(doctor.getFirstName());
        doctorToUpdate.setLastName(doctor.getLastName());
        doctorToUpdate.setDateOfBirth(doctor.getDateOfBirth());
        doctorToUpdate.setOffice(doctor.getOffice());

        doctorRepo.save(doctorToUpdate);

        return "Doctor updated successfully";
    }

    //Delete
    public String deleteDoctor(UUID id) {

        Optional<Doctor> doctor =
                doctorRepo.findById(id);

        if (doctor.isEmpty()) {
            return "Doctor not found";
        }

        doctorRepo.deleteById(id);

        return "Doctor deleted successfully";
    }

    public DoctorService(DoctorRepository doctorRepo) {
        this.doctorRepo = doctorRepo;
    }


}