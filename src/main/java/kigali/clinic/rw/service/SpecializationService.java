package kigali.clinic.rw.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.SpecializationRepository;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.repository.DoctorRepository;

@Service
public class SpecializationService {

    @Autowired
    private SpecializationRepository specializationRepo;
    @Autowired
    private DoctorRepository doctorRepo;

    // CREATE/Save
    public String saveSpecialization(
            Specialization specialization) {

        Optional<Specialization> existing =
                specializationRepo.findByName(
                        specialization.getName()
                );

        if (existing.isPresent()) {
            return "Specialization already exists";
        }

        specializationRepo.save(specialization);

        return "Specialization saved successfully";
    }

    // READ ALL
    public List<Specialization> getAllSpecializations() {
        return specializationRepo.findAll();
    }

    // READ ONE
    public Optional<Specialization> getOneSpecialization(
            UUID id) {

        return specializationRepo.findById(id);
    }

    // UPDATE
    public String updateSpecialization(
            Specialization specialization) {

        Optional<Specialization> existing =
                specializationRepo.findById(
                        specialization.getId()
                );

        if (existing.isEmpty()) {
            return "Specialization not found";
        }

        Specialization specializationToUpdate =
                existing.get();

        specializationToUpdate.setName(
                specialization.getName()
        );

        specializationRepo.save(
                specializationToUpdate
        );

        return "Specialization updated successfully";
    }

    // DELETE
    public String deleteSpecialization(UUID id) {

        Optional<Specialization> specialization =
                specializationRepo.findById(id);

        if (specialization.isEmpty()) {
            return "Specialization not found";
        }

        specializationRepo.deleteById(id);

        return "Specialization deleted successfully";
    }

    //The doctor specialization Assignment starts here;
    public String addDoctorToSpecialization(
            UUID specializationId,
            UUID doctorId) {

        Optional<Specialization> specialization =
                specializationRepo.findById(specializationId);

        if (specialization.isEmpty()) {
            return "Specialization not found";
        }

        Optional<Doctor> doctor =
                doctorRepo.findById(doctorId);

        if (doctor.isEmpty()) {
            return "Doctor not found";
        }

        Specialization spec = specialization.get();

        if (spec.getDoctors().contains(doctor.get())) {
            return "Doctor is already assigned to this specialization";
        }

        spec.getDoctors().add(doctor.get());

        specializationRepo.save(spec);

        return "Doctor assigned to specialization successfully";
    }

    // B3
    public List<Specialization> getUnusedSpecializations() {
        return specializationRepo.findUnusedSpecializations();
    }
}