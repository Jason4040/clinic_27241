package kigali.clinic.rw.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import kigali.clinic.rw.domain.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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

    // A2 (DERIVED): appointments in a status, earliest date first
    List<Appointment> findByStatusOrderByAppointmentDateAsc(AppointmentStatus status);

    // A3 (DERIVED): appointments between two dates (both inclusive), ordered by date
    List<Appointment> findByAppointmentDateBetweenOrderByAppointmentDateAsc(
            LocalDate start,
            LocalDate end
    );

    // A4 (DERIVED): is the doctor already booked on that date with a status other than the given one?
    boolean existsByDoctor_IdAndAppointmentDateAndStatusNot(
            UUID doctorId,
            LocalDate appointmentDate,
            AppointmentStatus status
    );

    // C1 (JPQL): number of appointments per status (statuses with 0 do not appear)
    @Query("""
    SELECT a.status, COUNT(a)
    FROM Appointment a
    GROUP BY a.status
    """)
    List<Object[]> countAppointmentsByStatus();

    // C3 (JPQL): offices ranked by appointment count (Appointment -> Doctor -> Office)
    // The service asks for page 0, size 1 so only the top row comes back.
    @Query("""
    SELECT o.name, o.officeNumber, COUNT(a)
    FROM Appointment a
    JOIN a.doctor d
    JOIN d.office o
    GROUP BY o.id, o.name, o.officeNumber
    ORDER BY COUNT(a) DESC
    """)
    List<Object[]> findBusiestOffice(Pageable pageable);

    // C4 (JPQL UPDATE): cancel everything for a doctor on a date, except COMPLETED
    @Modifying(clearAutomatically = true)
    @Query("""
    UPDATE Appointment a
    SET a.status = kigali.clinic.rw.domain.AppointmentStatus.CANCELLED
    WHERE a.doctor.id = :doctorId
      AND a.appointmentDate = :date
      AND a.status <> kigali.clinic.rw.domain.AppointmentStatus.COMPLETED
    """)
    int cancelDayForDoctor(@Param("doctorId") UUID doctorId,
                           @Param("date") LocalDate date);

    //  (JPQL DELETE): remove CANCELLED appointments dated before :date
    @Modifying(clearAutomatically = true)
    @Query("""
    DELETE FROM Appointment a
    WHERE a.status = kigali.clinic.rw.domain.AppointmentStatus.CANCELLED
      AND a.appointmentDate < :date
    """)
    int deleteCancelledBefore(@Param("date") LocalDate date);

    List<Appointment> findByDoctor_IdAndAppointmentDateAndStatusNot(
            UUID doctorId, LocalDate appointmentDate, AppointmentStatus status);

    List<Appointment> findByPatient_IdAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
            UUID patientId, LocalDate appointmentDate, List<AppointmentStatus> statuses);

    long countByAppointmentDate(LocalDate appointmentDate);

    long countByStatus(AppointmentStatus status);
}