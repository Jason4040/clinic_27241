package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Patient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.PatientRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class AppointmentService {
    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private PrescriptionRepository prescriptionRepo;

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


    //Pagination Querry

    public Page<Appointment> getAppointments(Pageable pageable) {

        return appointmentRepo.findAll(pageable);
    }

    // A2
    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        return appointmentRepo.findByStatusOrderByAppointmentDateAsc(status);
    }

    // A3
    public List<Appointment> getAppointmentsBetween(LocalDate start, LocalDate end) {
        return appointmentRepo
                .findByAppointmentDateBetweenOrderByAppointmentDateAsc(start, end);
    }

    // C1
    public List<Object[]> countAppointmentsByStatus() {
        return appointmentRepo.countAppointmentsByStatus();
    }

    // C4
    @Transactional
    public String cancelDay(UUID doctorId, LocalDate date) {

        int cancelled = appointmentRepo.cancelDayForDoctor(doctorId, date);

        return cancelled + " appointments cancelled";
    }

    // Bonus: delete old cancellations
    @Transactional
    public String deleteCancelledBefore(LocalDate date) {

        int deleted = appointmentRepo.deleteCancelledBefore(date);

        return deleted + " appointments deleted";
    }

    //CRUD
    // CREATE
    public String saveAppointment(Appointment appointment) {

        if (appointment.getDoctor() == null || appointment.getDoctor().getId() == null) {
            return "Doctor not found";
        }

        Optional<Doctor> doctor =
                doctorRepo.findById(appointment.getDoctor().getId());

        if (doctor.isEmpty()) {
            return "Doctor not found";
        }

        if (appointment.getPatient() == null || appointment.getPatient().getId() == null) {
            return "Patient not found";
        }

        Optional<Patient> patient =
                patientRepo.findById(appointment.getPatient().getId());

        if (patient.isEmpty()) {
            return "Patient not found";
        }

        if (appointment.getAppointmentDate() == null) {
            return "Appointment date is required";
        }

        if (appointment.getAppointmentDate().isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }

        // A4: no double booking (CANCELLED appointments do not block the date)
        if (appointmentRepo.existsByDoctor_IdAndAppointmentDateAndStatusNot(
                doctor.get().getId(),
                appointment.getAppointmentDate(),
                AppointmentStatus.CANCELLED)) {

            return "Doctor is already booked on that date";
        }

        appointment.setDoctor(doctor.get());
        appointment.setPatient(patient.get());
        appointment.setStatus(AppointmentStatus.SCHEDULED);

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

        if (prescriptionRepo.existsByAppointment_Id(id)) {
            return "That appointment has prescriptions, delete them first";
        }

        appointmentRepo.deleteById(id);

        return "Appointment deleted successfully";
    }

    // B2
    public String updateStatus(UUID id, AppointmentStatus newStatus) {

        Optional<Appointment> appointment = appointmentRepo.findById(id);

        if (appointment.isEmpty()) {
            return "The appointment with that id does not exist";
        }

        AppointmentStatus current = appointment.get().getStatus();
        boolean allowed = false;

        if (current == AppointmentStatus.SCHEDULED
                && (newStatus == AppointmentStatus.CONFIRMED
                || newStatus == AppointmentStatus.CANCELLED)) {
            allowed = true;
        }

        if (current == AppointmentStatus.CONFIRMED
                && (newStatus == AppointmentStatus.COMPLETED
                || newStatus == AppointmentStatus.CANCELLED)) {
            allowed = true;
        }

        if (!allowed) {
            return "Cannot change status from " + current + " to " + newStatus;
        }

        appointment.get().setStatus(newStatus);
        appointmentRepo.save(appointment.get());

        return "Appointment status updated successfully";
    }

    // B3
    public String rescheduleAppointment(UUID id, LocalDate newDate) {

        Optional<Appointment> appointment = appointmentRepo.findById(id);

        if (appointment.isEmpty()) {
            return "The appointment with that id does not exist";
        }

        Appointment appointmentToMove = appointment.get();

        if (appointmentToMove.getStatus() == AppointmentStatus.COMPLETED
                || appointmentToMove.getStatus() == AppointmentStatus.CANCELLED) {
            return "A " + appointmentToMove.getStatus()
                    + " appointment cannot be rescheduled";
        }

        if (newDate.isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }

        if (appointmentRepo.existsByDoctor_IdAndAppointmentDateAndStatusNot(
                appointmentToMove.getDoctor().getId(),
                newDate,
                AppointmentStatus.CANCELLED)) {

            return "Doctor is already booked on that date";
        }

        appointmentToMove.setAppointmentDate(newDate);
        appointmentToMove.setStatus(AppointmentStatus.SCHEDULED);

        appointmentRepo.save(appointmentToMove);

        return "Appointment rescheduled successfully";
    }

}