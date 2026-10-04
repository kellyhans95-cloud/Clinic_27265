package kigali.clinic.rw.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.sql.Date;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    Optional<Doctor> findByFirstNameAndLastNameAndDateOfBirth(String firstName, String lastName, Date dateOfBirth);
    boolean existsByOffice(Office office);
    Optional<Doctor> findByFirstNameAndLastName(String firstName, String lastName);

    @Query("""
            SELECT DISTINCT d
            FROM Doctor d
            JOIN d.specializations s
            WHERE LOWER(s.name) = LOWER(:name)
            """)
    List<Doctor> findBySpecializationNameIgnoreCase(@Param("name") String name);

    @Query("""
            SELECT d
            FROM Doctor d
            WHERE d.office IS NULL
            ORDER BY d.lastName ASC
            """)
    List<Doctor> findDoctorsWithoutOffice();
}
