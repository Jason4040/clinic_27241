package kigali.clinic.rw.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import kigali.clinic.rw.domain.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import kigali.clinic.rw.domain.Appointment;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    @Query("""
    SELECT a FROM Appointment a
    WHERE LOWER(a.reason) LIKE LOWER(CONCAT('%', :Kw, '%'))
    ORDER BY a.appointmentDate
    """)
    List<Appointment> searchByReason(@Param("Kw") String reason);

    List<Appointment> findByDoctor_IdAndStatusOrderByAppointmentDateAsc(
            UUID doctorId,
            AppointmentStatus status
    );

    List<Appointment> findByStatusOrderByAppointmentDateAsc(
            AppointmentStatus status
    );
      //pending appointments whose date has passed returned as Obj
    @Query("""
    SELECT a.patient.firstName,
           a.patient.lastName,
           a.doctor.firstName,
           a.doctor.lastName,
           a.appointmentDate
    FROM Appointment a
    WHERE a.status = kigali.clinic.rw.domain.AppointmentStatus.PENDING
      AND a.appointmentDate < CURRENT_DATE
    ORDER BY a.appointmentDate ASC
""")
    List<Object[]> findPastPendingAppointments();

    //the number of appointments for each Doctor ordered from the Doctor with the most appointments to the least
    @Query("""
    SELECT a.doctor.id,
           a.doctor.firstName,
           a.doctor.lastName,
           COUNT(a.id)
    FROM Appointment a
    GROUP BY a.doctor.id,
             a.doctor.firstName,
             a.doctor.lastName
    ORDER BY COUNT(a.id) DESC
""")
    List<Object[]> countAppointmentsPerDoctor();

    //Appointment for Doctors with the same specializzation
    @Query("""
    SELECT a
    FROM Appointment a
    JOIN a.doctor d
    JOIN d.specializations s
    WHERE s.name = :specializationName
    ORDER BY a.appointmentDate ASC
""")
    List<Appointment> findAppointmentsBySpecialization(
            @Param("specializationName") String specializationName
    );

    Page<Appointment> findAll(Pageable pageable);

    List<Appointment> findByAppointmentDateBetweenOrderByAppointmentDateAsc(
            LocalDate start,
            LocalDate end
    );


}

