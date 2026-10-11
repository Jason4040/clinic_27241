package kigali.clinic.rw.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.print.Doc;

import kigali.clinic.rw.domain.Office;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import kigali.clinic.rw.domain.Doctor;
import java.sql.Date;


@Repository 
public interface DoctorRepository extends JpaRepository<Doctor,UUID> {


    Optional<Doctor> findByFirstNameAndLastNameAndDateOfBirth(
            String firstName,
            String lastName,
            Date dateOfBirth
    );
    boolean existsByOffice(Office office);

    // B1 (JPQL): doctors holding a specialization, case-insensitive
    @Query("""
    SELECT DISTINCT d
    FROM Doctor d
    JOIN d.specializations s
    WHERE LOWER(s.name) = LOWER(:name)
    """)
    List<Doctor> findBySpecializationName(@Param("name") String name);

    // B2 (JPQL): doctors without an office, sorted by last name
    @Query("""
    SELECT d
    FROM Doctor d
    WHERE d.office IS NULL
    ORDER BY d.lastName
    """)
    List<Doctor> findDoctorsWithoutOffice();

    boolean existsByOfficeAndIdNot(Office office, UUID id);

    @Query("""
SELECT d
FROM Doctor d
WHERE LOWER(d.firstName) LIKE LOWER(CONCAT('%', :name, '%'))
   OR LOWER(d.lastName) LIKE LOWER(CONCAT('%', :name, '%'))
ORDER BY d.lastName
""")
    List<Doctor> searchByName(@Param("name") String name);

    @Query("""
SELECT d.firstName, d.lastName, COUNT(a)
FROM Doctor d
JOIN d.appointments a
WHERE a.status = kigali.clinic.rw.domain.AppointmentStatus.COMPLETED
  AND a.appointmentDate BETWEEN :start AND :end
GROUP BY d.id, d.firstName, d.lastName
ORDER BY COUNT(a) DESC
""")
    List<Object[]> findWorkload(@Param("start") LocalDate start,
                                @Param("end") LocalDate end);

}
