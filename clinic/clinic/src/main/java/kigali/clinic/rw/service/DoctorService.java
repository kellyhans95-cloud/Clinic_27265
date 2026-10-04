package kigali.clinic.rw.service;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.OfficeRepository;
import kigali.clinic.rw.repository.SpecializationRepository;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepo;
    @Autowired
    private OfficeRepository officeRepository;
    @Autowired
    private SpecializationRepository specializationRepo;

    public String deleteOneDoctor(UUID doctorId) {
        Optional<Doctor> getOneDoctor = doctorRepo.findById(doctorId);
        if (getOneDoctor.isPresent()) {
            doctorRepo.deleteById(getOneDoctor.get().getId());
            return "Doctor with this id " + doctorId + " is deleted successfully";
        } else {
            return "we don't have doctor with that id " + doctorId;
        }
    }

    public String updateDoctor(UUID doctorId, Doctor updatedDoctor) {
        Optional<Doctor> existingDoctorOpt = doctorRepo.findById(doctorId);
        if (existingDoctorOpt.isEmpty()) {
            return "we don't have doctor with that id " + doctorId;
        }
        Doctor doctor = existingDoctorOpt.get();
        if (updatedDoctor.getFirstName() != null) {
            doctor.setFirstName(updatedDoctor.getFirstName());
        }
        if (updatedDoctor.getLastName() != null) {
            doctor.setLastName(updatedDoctor.getLastName());
        }
        if (updatedDoctor.getDateOfBirth() != null) {
            doctor.setDateOfBirth(updatedDoctor.getDateOfBirth());
        }
        doctorRepo.save(doctor);
        return "Doctor with this id " + doctorId + " is updated successfully";
    }

    public Optional<Doctor> getOneDoctor(UUID doctorId) {
        return doctorRepo.findById(doctorId);
    }

    public Iterable<Doctor> getAllDoctors() {
        return doctorRepo.findAll();
    }

    public String saveDoctor2(Doctor doctor, int officeNumber) {
        Optional<Doctor> getOneDoctor = doctorRepo.findByFirstNameAndLastNameAndDateOfBirth(
                doctor.getFirstName(), doctor.getLastName(), doctor.getDateOfBirth());
        if (getOneDoctor.isPresent()) {
            return "Doctor with this name ... already exists";
        }
        Optional<Office> getOneOffice = officeRepository.findByOfficeNumber(officeNumber);
        if (getOneOffice.isPresent()) {
            Boolean checkIfOfficeIsAssigned = doctorRepo.existsByOffice(getOneOffice.get());
            if (!checkIfOfficeIsAssigned) {
                doctor.setOffice(getOneOffice.get());
                doctorRepo.save(doctor);
                return "Doctor saved successfully and assigned to office number " + officeNumber;
            } else {
                return "This office number " + officeNumber + " is already assigned to another doctor";
            }
        } else {
            return "Office with number " + officeNumber + " does not exist";
        }
    }

    public String saveDoctorWithoutOffice(Doctor doctor) {
        Optional<Doctor> getOneDoctor = doctorRepo.findByFirstNameAndLastNameAndDateOfBirth(
                doctor.getFirstName(), doctor.getLastName(), doctor.getDateOfBirth());
        if (getOneDoctor.isPresent()) {
            return "Doctor with this name ... already exists";
        }
        doctorRepo.save(doctor);
        return "Doctor saved successfully";
    }

    public String assignSpecializationToDoctor(UUID doctorId, UUID specializationId) {
        Optional<Doctor> doctorOpt = doctorRepo.findById(doctorId);
        if (doctorOpt.isEmpty()) {
            return "Doctor with id " + doctorId + " not found";
        }
        Optional<Specialization> specializationOpt = specializationRepo.findById(specializationId);
        if (specializationOpt.isEmpty()) {
            return "Specialization with id " + specializationId + " not found";
        }
        Doctor doctor = doctorOpt.get();
        Specialization specialization = specializationOpt.get();
        doctor.getSpecializations().add(specialization);
        specialization.getDoctors().add(doctor);
        doctorRepo.save(doctor);
        return "Specialization assigned successfully";
    }

    public List<Doctor> getDoctorsBySpecialization(String name) {
        return doctorRepo.findBySpecializationNameIgnoreCase(name);
    }

    public List<Doctor> getDoctorsWithoutOffice() {
        return doctorRepo.findDoctorsWithoutOffice();
    }
}
