package kigali.clinic.rw.service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.PatientRepository;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    public String savePatient(Patient patient) {
        Optional<Patient> getOnePatient = patientRepo.findByFirstNameAndLastNameAndDateOfBirth(
                patient.getFirstName(), patient.getLastName(), patient.getDateOfBirth());
        if (getOnePatient.isPresent()) {
            return "Patient with this name " + patient.getFirstName() + " " + patient.getLastName()
                    + " and date of birth " + patient.getDateOfBirth() + " already exists";
        }
        patientRepo.save(patient);
        return "saved successfully";
    }

    public String deleteOnePatient(UUID patientId) {
        Optional<Patient> getOnePatient = patientRepo.findById(patientId);
        if (getOnePatient.isPresent()) {
            patientRepo.deleteById(getOnePatient.get().getId());
            return "Patient with this id " + patientId + " is deleted successfully";
        } else {
            return "we don't have patient with that id " + patientId;
        }
    }

    public String updatePatient(UUID patientId, Patient updatedPatient) {
        Optional<Patient> existingPatientOpt = patientRepo.findById(patientId);
        if (existingPatientOpt.isEmpty()) {
            return "we don't have patient with that id " + patientId;
        }
        Patient patient = existingPatientOpt.get();
        if (updatedPatient.getFirstName() != null) {
            patient.setFirstName(updatedPatient.getFirstName());
        }
        if (updatedPatient.getLastName() != null) {
            patient.setLastName(updatedPatient.getLastName());
        }
        if (updatedPatient.getDateOfBirth() != null) {
            patient.setDateOfBirth(updatedPatient.getDateOfBirth());
        }
        if (updatedPatient.getSsNumber() != null) {
            patient.setSsNumber(updatedPatient.getSsNumber());
        }
        patientRepo.save(patient);
        return "Patient with this id " + patientId + " is updated successfully";
    }

    public Optional<Patient> getOnePatient(UUID patientId) {
        return patientRepo.findById(patientId);
    }

    public Iterable<Patient> getAllPatients() {
        return patientRepo.findAll();
    }

    public List<Patient> getPatientsByLastName(String lastName) {
        return patientRepo.findByLastNameIgnoreCaseOrderByFirstNameAsc(lastName);
    }

    public Object getPatientsOfDoctor(UUID doctorId) {
        if (!doctorRepo.existsById(doctorId)) {
            return "The doctor with that id does not exist";
        }
        return patientRepo.findDistinctPatientsByDoctorId(doctorId);
    }

    public List<Patient> getFrequentPatients(long min) {
        return patientRepo.findFrequentPatients(min);
    }

    public Object getUpcomingAppointments(String ssNumber) {
        Optional<Patient> patientOpt = patientRepo.findBySsNumber(ssNumber);
        if (patientOpt.isEmpty()) {
            return "That patient with that ssnumber does not exist";
        }
        Date today = Date.valueOf(LocalDate.now());
        List<AppointmentStatus> statuses = List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED);
        List<Appointment> appointments = appointmentRepo
                .findByPatient_SsNumberAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
                        ssNumber, today, statuses);
        return appointments;
    }
}
