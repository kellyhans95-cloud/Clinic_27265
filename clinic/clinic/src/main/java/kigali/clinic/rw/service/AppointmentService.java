package kigali.clinic.rw.service;

import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.PatientRepository;

@Service
public class AppointmentService {

    private AppointmentRepository appointmentRepo;
    private PatientRepository patientRepo;
    private DoctorRepository doctorRepo;

    public AppointmentService(AppointmentRepository appointmentRepo, PatientRepository patientRepo, DoctorRepository doctorRepo) {
        this.appointmentRepo = appointmentRepo;
        this.patientRepo = patientRepo;
        this.doctorRepo = doctorRepo;
    }

    public String saveAppointment(Appointment appointment, String ssn, String doctorFirstName, String doctorLastName) {
        Optional<Patient> getPatient = patientRepo.findBySsn(ssn);
        Optional<Doctor> getDoctor = doctorRepo.findByFirstNameAndLastName(doctorFirstName, doctorLastName);

        if (getPatient.isEmpty()) {
            return "we don't have patient with that ssn " + ssn;
        }
        if (getDoctor.isEmpty()) {
            return "we don't have doctor with that name " + doctorFirstName + " " + doctorLastName;
        }

        Doctor doctor = getDoctor.get();
        if (appointment.getAppointmentDate() != null
                && appointmentRepo.existsByDoctor_IdAndAppointmentDateAndStatusNot(
                        doctor.getId(), appointment.getAppointmentDate(), AppointmentStatus.CANCELLED)) {
            return "Doctor is already booked on that date";
        }

        appointment.setPatient(getPatient.get());
        appointment.setDoctor(doctor);
        appointmentRepo.save(appointment);
        return "Appointment saved successfully";
    }

    public String deleteOneAppointment(UUID appointmentId) {
        Optional<Appointment> getOne = appointmentRepo.findById(appointmentId);
        if (getOne.isPresent()) {
            appointmentRepo.deleteById(appointmentId);
            return "Appointment with this id " + appointmentId + " is deleted successfully";
        } else {
            return "we don't have appointment with that id " + appointmentId;
        }
    }

    public String updateAppointment(UUID appointmentId, Appointment updatedAppointment) {
        Optional<Appointment> existingOpt = appointmentRepo.findById(appointmentId);
        if (existingOpt.isEmpty()) {
            return "we don't have appointment with that id " + appointmentId;
        }
        Appointment appointment = existingOpt.get();
        if (updatedAppointment.getAppointmentDate() != null) {
            appointment.setAppointmentDate(updatedAppointment.getAppointmentDate());
        }
        if (updatedAppointment.getReason() != null) {
            appointment.setReason(updatedAppointment.getReason());
        }
        if (updatedAppointment.getStatus() != null) {
            appointment.setStatus(updatedAppointment.getStatus());
        }
        appointmentRepo.save(appointment);
        return "Appointment with this id " + appointmentId + " is updated successfully";
    }

    public Optional<Appointment> getOneAppointment(UUID appointmentId) {
        return appointmentRepo.findById(appointmentId);
    }

    public Iterable<Appointment> getAllAppointments() {
        return appointmentRepo.findAll();
    }

    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        return appointmentRepo.findByStatusOrderByAppointmentDateAsc(status);
    }

    public List<Appointment> getAppointmentsBetween(Date start, Date end) {
        return appointmentRepo.findByAppointmentDateBetweenOrderByAppointmentDateAsc(start, end);
    }

    public List<Appointment> getScheduledAppointmentsForDoctor(UUID doctorId) {
        return appointmentRepo.findByDoctorIdAndStatusOrderByAppointmentDateAsc(doctorId, AppointmentStatus.SCHEDULED);
    }

    public List<Appointment> getOverdueScheduledAppointments() {
        Date today = new Date(System.currentTimeMillis());
        return appointmentRepo.findOverdueScheduledAppointments(today);
    }

    public List<Object[]> getAppointmentCountPerDoctor() {
        return appointmentRepo.countAppointmentsPerDoctor();
    }

    public List<Appointment> getAppointmentsByDoctorSpecialization(String specializationName) {
        return appointmentRepo.findByDoctorSpecialization(specializationName);
    }

    public Page<Appointment> getPaginatedAppointmentsForDoctor(UUID doctorId, int pageNumber) {
        Pageable pageable = PageRequest.of(pageNumber, 10, Sort.by("appointmentDate").ascending());
        return appointmentRepo.findByDoctorId(doctorId, pageable);
    }

    public List<Object[]> getAppointmentStatsByStatus() {
        return appointmentRepo.countAppointmentsByStatus();
    }

    @Transactional
    public String cancelAppointmentsForDoctorOnDay(UUID doctorId, Date date) {
        int count = appointmentRepo.cancelAppointmentsForDoctorOnDate(doctorId, date);
        return count + " appointments cancelled";
    }

    @Transactional
    public String deleteCancelledAppointmentsBefore(Date date) {
        int count = appointmentRepo.deleteCancelledAppointmentsBefore(date);
        return count + " appointments deleted";
    }

    public Page<Appointment> getAppointmentsPage(Pageable pageable) {
        return appointmentRepo.findAll(pageable);
    }
}
