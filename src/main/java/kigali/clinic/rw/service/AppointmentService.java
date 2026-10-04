package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Doctor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;

@Service
public class AppointmentService {
    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    public List<Appointment> getPendingAppointmentsByDoctor(
            UUID doctorId) {

        return appointmentRepo
                .findByDoctor_IdAndStatusOrderByAppointmentDateAsc(
                        doctorId,
                        AppointmentStatus.PENDING
                );
    }

    public List<Object[]> getPastPendingAppointments() {

        return appointmentRepo.findPastPendingAppointments();
    }
     //appointments for each doc most to least
    public List<Object[]> countAppointmentsPerDoctor() {

        return appointmentRepo.countAppointmentsPerDoctor();
    }

    //Appointment for Doctors with the same specializzation
    public List<Appointment> getAppointmentsBySpecialization(
            String specializationName) {

        return appointmentRepo
                .findAppointmentsBySpecialization(
                        specializationName
                );
    }

    public List<Appointment> getAppointmentsByStatus(
            AppointmentStatus status) {

        return appointmentRepo
                .findByStatusOrderByAppointmentDateAsc(status);
    }


    //Pagination Querry

    public Page<Appointment> getAppointments(
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(page, size);

        return appointmentRepo.findAll(pageable);
    }



    //CRUD
    // CREATE
    public String saveAppointment(Appointment appointment) {
        Optional<Doctor> doctor =
                doctorRepo.findById(appointment.getDoctor().getId());

        if (doctor.isEmpty()) {
            return "Doctor not found";
        }

        appointment.setDoctor(doctor.get());

        appointmentRepo.save(appointment);

        return "Appointment saved successfully";
    }

    //  READ ALL
    public List<Appointment> getAllAppointments() {
        return appointmentRepo.findAll();
    }

    // READ ONE
    public Optional<Appointment> getOneAppointment(UUID id) {
        return appointmentRepo.findById(id);
    }

    // UPDATE
    public String updateAppointment(Appointment appointment) {

        Optional<Appointment> existingAppointment =
                appointmentRepo.findById(appointment.getId());

        if (existingAppointment.isEmpty()) {
            return "Appointment not found";
        }

        Appointment appointmentToUpdate = existingAppointment.get();

        appointmentToUpdate.setAppointmentDate(appointment.getAppointmentDate());
        appointmentToUpdate.setReason(appointment.getReason());
        appointmentToUpdate.setStatus(appointment.getStatus());
        appointmentToUpdate.setPatient(appointment.getPatient());
        appointmentToUpdate.setDoctor(appointment.getDoctor());

        appointmentRepo.save(appointmentToUpdate);

        return "Appointment updated successfully";
    }

    // DELETE
    public String deleteAppointment(UUID id) {

        Optional<Appointment> appointment =
                appointmentRepo.findById(id);

        if (appointment.isEmpty()) {
            return "Appointment not found";
        }

        appointmentRepo.deleteById(id);

        return "Appointment deleted successfully";
    }

    public List<Appointment> getAppointmentsBetween(
            LocalDate start,
            LocalDate end) {

        return appointmentRepo
                .findByAppointmentDateBetweenOrderByAppointmentDateAsc(
                        start,
                        end
                );
    }
}