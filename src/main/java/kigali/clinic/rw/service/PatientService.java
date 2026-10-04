package kigali.clinic.rw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.PatientRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepo;

    public String savePatient(Patient patient) {

        patientRepo.save(patient);

        return "Patient saved successfully";
    }

    public List<Patient> getAllPatients() {
        return patientRepo.findAll();
    }

    public Optional<Patient> getOnePatient(UUID id) {
        return patientRepo.findById(id);
    }

    //Update
    public String updatePatient(Patient patient) {
        Optional<Patient> existingPatient =
                patientRepo.findById(patient.getId());

        if (existingPatient.isEmpty()) {
            return "Patient not found";
        }
        Patient patientToUpdate = existingPatient.get();

        patientToUpdate.setFirstName(patient.getFirstName());
        patientToUpdate.setLastName(patient.getLastName());
        patientToUpdate.setDateOfBirth(patient.getDateOfBirth());

        patientRepo.save(patientToUpdate);

        return "Patient Updated Successfully";
    }

    public String deletePatient(UUID id) {

        Optional<Patient> patient = patientRepo.findById(id);

        if (patient.isPresent()) {

            patientRepo.deleteById(id);

            return "Patient deleted successfully";

        } else {

            return "Patient not found";
        }
    }

    public List<Patient> getPatientsByLastName(String lastName) {

        return patientRepo
                .findByLastNameIgnoreCaseOrderByFirstNameAsc(
                        lastName
                );
    }
}