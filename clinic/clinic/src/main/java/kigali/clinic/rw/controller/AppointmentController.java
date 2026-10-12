package kigali.clinic.rw.controller;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.service.AppointmentService;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping(value = "/save", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> saveAppointment(@RequestBody Appointment appointment,
                                             @RequestParam String ssn,
                                             @RequestParam String doctorFirstName,
                                             @RequestParam String doctorLastName) {
        String returnedMessage = appointmentService.saveAppointment(appointment, ssn, doctorFirstName, doctorLastName);
        if ("Appointment date cannot be in the past".equals(returnedMessage)) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.BAD_REQUEST);
        } else if ("Doctor is already booked on that date".equals(returnedMessage)) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.CREATED);
        }
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<?> deleteOneAppointment(@PathVariable UUID id) {
        String returnedMessage = appointmentService.deleteOneAppointment(id);
        if ("That appointment has prescriptions, delete them first".equals(returnedMessage)) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    @PatchMapping(value = "/{id}/status")
    public ResponseEntity<?> updateAppointmentStatus(@PathVariable UUID id,
                                                     @RequestParam AppointmentStatus status) {
        String returnedMessage = appointmentService.updateAppointmentStatus(id, status);
        if ("The appointment with that id does not exist".equals(returnedMessage)) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        } else if (returnedMessage.startsWith("Cannot change status from")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.BAD_REQUEST);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        }
    }

    @PatchMapping(value = "/{id}/reschedule")
    public ResponseEntity<?> rescheduleAppointment(@PathVariable UUID id, @RequestParam String newDate) {
        Date sqlDate = Date.valueOf(LocalDate.parse(newDate));
        String returnedMessage = appointmentService.rescheduleAppointment(id, sqlDate);
        if ("The appointment with that id does not exist".equals(returnedMessage)) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        } else if ("A COMPLETED appointment cannot be rescheduled".equals(returnedMessage)
                || "A CANCELLED appointment cannot be rescheduled".equals(returnedMessage)
                || "Appointment date cannot be in the past".equals(returnedMessage)) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.BAD_REQUEST);
        } else if ("Doctor is already booked on that date".equals(returnedMessage)) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        }
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<?> updateAppointment(@PathVariable UUID id, @RequestBody Appointment appointment) {
        String returnedMessage = appointmentService.updateAppointment(id, appointment);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    @GetMapping(value = "/all")
    public ResponseEntity<?> getAllAppointments() {
        return new ResponseEntity<>(appointmentService.getAllAppointments(), HttpStatus.OK);
    }

    @GetMapping("/by-status")
    public ResponseEntity<List<Appointment>> getAppointmentsByStatus(@RequestParam AppointmentStatus status) {
        return new ResponseEntity<>(appointmentService.getAppointmentsByStatus(status), HttpStatus.OK);
    }

    @GetMapping("/between")
    public ResponseEntity<List<Appointment>> getAppointmentsBetween(@RequestParam String start,
                                                                    @RequestParam String end) {
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        Date sqlStart = Date.valueOf(startDate);
        Date sqlEnd = Date.valueOf(endDate);
        return new ResponseEntity<>(appointmentService.getAppointmentsBetween(sqlStart, sqlEnd), HttpStatus.OK);
    }

    @GetMapping("/stats/by-status")
    public ResponseEntity<List<Object[]>> getAppointmentStatsByStatus() {
        return new ResponseEntity<>(appointmentService.getAppointmentStatsByStatus(), HttpStatus.OK);
    }

    @PatchMapping("/cancel-day")
    public ResponseEntity<String> cancelAppointmentsForDoctorOnDay(@RequestParam UUID doctorId,
                                                                   @RequestParam String date) {
        Date sqlDate = Date.valueOf(LocalDate.parse(date));
        return new ResponseEntity<>(appointmentService.cancelAppointmentsForDoctorOnDay(doctorId, sqlDate),
                HttpStatus.OK);
    }

    @GetMapping("/page")
    public ResponseEntity<Page<Appointment>> getAppointmentsPage(@RequestParam(defaultValue = "0") int page,
                                                                 @RequestParam(defaultValue = "5") int size,
                                                                 @RequestParam(defaultValue = "appointmentDate,desc") String sort) {
        String[] sortParts = sort.split(",");
        Sort.Direction direction = sortParts.length > 1 && "desc".equalsIgnoreCase(sortParts[1])
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParts[0]));
        return new ResponseEntity<>(appointmentService.getAppointmentsPage(pageable), HttpStatus.OK);
    }

    @DeleteMapping("/cancelled-before")
    public ResponseEntity<String> deleteCancelledAppointmentsBefore(@RequestParam String date) {
        Date sqlDate = Date.valueOf(LocalDate.parse(date));
        return new ResponseEntity<>(appointmentService.deleteCancelledAppointmentsBefore(sqlDate), HttpStatus.OK);
    }

    @GetMapping(value = "/doctor/{doctorId}/scheduled")
    public ResponseEntity<?> getScheduledAppointmentsForDoctor(@PathVariable UUID doctorId) {
        List<Appointment> result = appointmentService.getScheduledAppointmentsForDoctor(doctorId);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping(value = "/overdue")
    public ResponseEntity<?> getOverdueScheduledAppointments() {
        List<Appointment> result = appointmentService.getOverdueScheduledAppointments();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping(value = "/count-per-doctor")
    public ResponseEntity<?> getAppointmentCountPerDoctor() {
        List<Object[]> result = appointmentService.getAppointmentCountPerDoctor();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping(value = "/by-specialization")
    public ResponseEntity<?> getAppointmentsByDoctorSpecialization(@RequestParam String specializationName) {
        List<Appointment> result = appointmentService.getAppointmentsByDoctorSpecialization(specializationName);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping(value = "/doctor/{doctorId}/paginated")
    public ResponseEntity<?> getPaginatedAppointmentsForDoctor(@PathVariable UUID doctorId,
                                                                 @RequestParam(defaultValue = "0") int page) {
        Page<Appointment> result = appointmentService.getPaginatedAppointmentsForDoctor(doctorId, page);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<?> getOneAppointment(@PathVariable UUID id) {
        Optional<Appointment> appointment = appointmentService.getOneAppointment(id);
        return new ResponseEntity<>(appointment, HttpStatus.OK);
    }
}
