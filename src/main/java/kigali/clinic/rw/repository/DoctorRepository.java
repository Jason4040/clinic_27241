package kigali.clinic.rw.repository;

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

}
