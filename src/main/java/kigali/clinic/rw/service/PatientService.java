
package kigali.clinic.rw.service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.PatientRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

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

        if (patient.getSsNumber() != null) {
            patientToUpdate.setSsNumber(patient.getSsNumber());
        }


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

    // D2: empty Optional means no patient with that ssNumber
    public Optional<List<Appointment>> getUpcomingAppointments(String ssNumber) {

        Optional<Patient> patient = patientRepo.findBySsNumber(ssNumber);

        if (patient.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(
                appointmentRepo
                        .findByPatient_IdAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
                                patient.get().getId(),
                                LocalDate.now(),
                                List.of(AppointmentStatus.SCHEDULED,
                                        AppointmentStatus.CONFIRMED)
                        )
        );
    }
}