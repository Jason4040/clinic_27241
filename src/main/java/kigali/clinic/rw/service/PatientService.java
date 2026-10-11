package kigali.clinic.rw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.PatientRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    public String savePatient(Patient patient) {
        if (patient.getSsNumber() != null
                && patientRepo.findBySsNumber(patient.getSsNumber()).isPresent()) {
            return "A patient with that ssNumber already exists";
        }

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

    // A1
    public List<Patient> getPatientsByLastName(String lastName) {
        return patientRepo.findByLastNameIgnoreCaseOrderByFirstNameAsc(lastName);
    }

    // B4: empty Optional means the doctor does not exist
    public Optional<List<Patient>> getPatientsOfDoctor(UUID doctorId) {

        if (!doctorRepo.existsById(doctorId)) {
            return Optional.empty();
        }

        return Optional.of(patientRepo.findPatientsOfDoctor(doctorId));
    }

    // C2
    public List<Patient> getFrequentPatients(long min) {
        return patientRepo.findFrequentPatients(min);
    }
}