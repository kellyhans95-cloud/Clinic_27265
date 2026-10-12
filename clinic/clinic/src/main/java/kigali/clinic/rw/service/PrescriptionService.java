package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    public String savePrescription(Prescription prescription, UUID appointmentId) {
        Optional<Appointment> appointmentOpt = appointmentRepo.findById(appointmentId);
        if (appointmentOpt.isEmpty()) {
            return "The appointment with that id does not exist";
        }
        Appointment appointment = appointmentOpt.get();
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            return "Prescriptions are only for COMPLETED appointments";
        }
        prescription.setAppointment(appointment);
        prescription.setIssuedDate(LocalDate.now());
        prescriptionRepo.save(prescription);
        return "Prescription saved successfully";
    }

    public Object getPrescriptionsOfAppointment(UUID appointmentId) {
        Optional<Appointment> appointmentOpt = appointmentRepo.findById(appointmentId);
        if (appointmentOpt.isEmpty()) {
            return "The appointment with that id does not exist";
        }
        return prescriptionRepo.findByAppointment(appointmentOpt.get());
    }

    public List<Prescription> getPrescriptionsOfPatient(String ssNumber) {
        return prescriptionRepo.findByPatientSsNumber(ssNumber);
    }

    public String updatePrescription(UUID id, Prescription updated) {
        Optional<Prescription> existingOpt = prescriptionRepo.findById(id);
        if (existingOpt.isEmpty()) {
            return "The prescription with that id does not exist";
        }
        Prescription prescription = existingOpt.get();
        if (updated.getMedicineName() != null) {
            prescription.setMedicineName(updated.getMedicineName());
        }
        if (updated.getDosage() != null) {
            prescription.setDosage(updated.getDosage());
        }
        prescription.setDurationDays(updated.getDurationDays());
        prescriptionRepo.save(prescription);
        return "Prescription updated successfully";
    }

    public String deletePrescription(UUID id) {
        Optional<Prescription> existingOpt = prescriptionRepo.findById(id);
        if (existingOpt.isEmpty()) {
            return "The prescription with that id does not exist";
        }
        prescriptionRepo.deleteById(id);
        return "Prescription deleted successfully";
    }

    public List<Object[]> getTopMedicines() {
        return prescriptionRepo.findTopMedicines();
    }
}
