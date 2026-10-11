package kigali.clinic.rw.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

    Optional<Patient> findByFirstNameAndLastNameAndDateOfBirth(
            String firstName,
            String lastName,
            Date dateOfBirth
    );



    // A1 (DERIVED): case-insensitive last name, sorted by first name A-Z
    List<Patient> findByLastNameIgnoreCaseOrderByFirstNameAsc(String lastName);

    // B4 (JPQL): each patient with at least one appointment with the doctor, listed once
    @Query("""
    SELECT DISTINCT p
    FROM Patient p
    JOIN p.appointments a
    WHERE a.doctor.id = :doctorId
    ORDER BY p.lastName, p.firstName
    """)
    List<Patient> findPatientsOfDoctor(@Param("doctorId") UUID doctorId);

    // C2 (JPQL): patients with at least :min appointments, most appointments first
    @Query("""
    SELECT p
    FROM Patient p
    JOIN p.appointments a
    GROUP BY p
    HAVING COUNT(a) >= :min
    ORDER BY COUNT(a) DESC
    """)
    List<Patient> findFrequentPatients(@Param("min") long min);

    Optional<Patient> findBySsNumber(String ssNumber);
}