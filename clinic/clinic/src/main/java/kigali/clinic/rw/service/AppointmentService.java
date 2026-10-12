package kigali.clinic.rw.service;

import java.sql.Date;
import java.time.LocalDate;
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
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class AppointmentService {

    private AppointmentRepository appointmentRepo;
    private PatientRepository patientRepo;
    private DoctorRepository doctorRepo;
    private PrescriptionRepository prescriptionRepo;

    public AppointmentService(AppointmentRepository appointmentRepo, PatientRepository patientRepo,
            DoctorRepository doctorRepo, PrescriptionRepository prescriptionRepo) {
        this.appointmentRepo = appointmentRepo;
        this.patientRepo = patientRepo;
        this.doctorRepo = doctorRepo;
        this.prescriptionRepo = prescriptionRepo;
    }

    public String saveAppointment(Appointment appointment, String ssn, String doctorFirstName, String doctorLastName) {
        if (appointment.getAppointmentDate() != null
                && appointment.getAppointmentDate().toLocalDate().isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }

        Optional<Patient> getPatient = patientRepo.findBySsNumber(ssn);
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
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentRepo.save(appointment);
        return "Appointment saved successfully";
    }

    public String deleteOneAppointment(UUID appointmentId) {
        Optional<Appointment> getOne = appointmentRepo.findById(appointmentId);
        if (getOne.isEmpty()) {
            return "we don't have appointment with that id " + appointmentId;
        }
        if (prescriptionRepo.existsByAppointment_Id(appointmentId)) {
            return "That appointment has prescriptions, delete them first";
        }
        appointmentRepo.deleteById(appointmentId);
        return "Appointment with this id " + appointmentId + " is deleted successfully";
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
        appointmentRepo.save(appointment);
        return "Appointment with this id " + appointmentId + " is updated successfully";
    }

    public String updateAppointmentStatus(UUID appointmentId, AppointmentStatus newStatus) {
        Optional<Appointment> existingOpt = appointmentRepo.findById(appointmentId);
        if (existingOpt.isEmpty()) {
            return "The appointment with that id does not exist";
        }
        Appointment appointment = existingOpt.get();
        AppointmentStatus current = appointment.getStatus();
        boolean allowed = false;
        if (current == AppointmentStatus.SCHEDULED) {
            if (newStatus == AppointmentStatus.CONFIRMED || newStatus == AppointmentStatus.CANCELLED) {
                allowed = true;
            }
        } else if (current == AppointmentStatus.CONFIRMED) {
            if (newStatus == AppointmentStatus.COMPLETED || newStatus == AppointmentStatus.CANCELLED) {
                allowed = true;
            }
        }
        if (!allowed) {
            return "Cannot change status from " + current + " to " + newStatus;
        }
        appointment.setStatus(newStatus);
        appointmentRepo.save(appointment);
        return "Appointment status updated successfully";
    }

    public String rescheduleAppointment(UUID appointmentId, Date newDate) {
        Optional<Appointment> existingOpt = appointmentRepo.findById(appointmentId);
        if (existingOpt.isEmpty()) {
            return "The appointment with that id does not exist";
        }
        Appointment appointment = existingOpt.get();
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            return "A COMPLETED appointment cannot be rescheduled";
        }
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return "A CANCELLED appointment cannot be rescheduled";
        }
        if (newDate.toLocalDate().isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }
        if (appointmentRepo.existsByDoctor_IdAndAppointmentDateAndStatusNotAndIdNot(
                appointment.getDoctor().getId(), newDate, AppointmentStatus.CANCELLED, appointmentId)) {
            return "Doctor is already booked on that date";
        }
        appointment.setAppointmentDate(newDate);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentRepo.save(appointment);
        return "Appointment rescheduled successfully";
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
