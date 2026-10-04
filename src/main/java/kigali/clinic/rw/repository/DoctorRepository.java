package kigali.clinic.rw.repository;

import java.util.Optional;
import java.util.UUID;

import javax.print.Doc;

import kigali.clinic.rw.domain.Office;
import org.springframework.data.jpa.repository.JpaRepository;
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


}
