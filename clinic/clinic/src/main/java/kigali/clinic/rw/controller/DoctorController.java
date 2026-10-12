package kigali.clinic.rw.controller;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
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

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.service.DoctorService;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @PostMapping(value = "/save", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> saveDoctor(@RequestBody Doctor doctor,
                                        @RequestParam(required = false) Integer officeNumber) {
        String returnedMessage;
        if (officeNumber == null) {
            returnedMessage = doctorService.saveDoctorWithoutOffice(doctor);
        } else {
            returnedMessage = doctorService.saveDoctor2(doctor, officeNumber);
        }
        return new ResponseEntity<>(returnedMessage, HttpStatus.CREATED);
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<?> deleteOneDoctor(@PathVariable("id") UUID doctorId) {
        String returnedMessage = doctorService.deleteOneDoctor(doctorId);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<?> updateDoctor(@PathVariable UUID id, @RequestBody Doctor doctor) {
        String returnedMessage = doctorService.updateDoctor(id, doctor);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    @GetMapping(value = "/all")
    public ResponseEntity<?> getAllDoctors() {
        return new ResponseEntity<>(doctorService.getAllDoctors(), HttpStatus.OK);
    }

    @PutMapping(value = "/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> addSpecializationToDoctor(@PathVariable UUID doctorId,
                                                       @PathVariable UUID specializationId) {
        String returnedMessage = doctorService.addSpecializationToDoctor(doctorId, specializationId);
        if (returnedMessage.equals("The doctor with that id does not exist")
                || returnedMessage.equals("That specialization does not exist")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        } else if (returnedMessage.equals("The doctor already has that specialization")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        }
    }

    @DeleteMapping(value = "/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> removeSpecializationFromDoctor(@PathVariable UUID doctorId,
                                                            @PathVariable UUID specializationId) {
        String returnedMessage = doctorService.removeSpecializationFromDoctor(doctorId, specializationId);
        if (returnedMessage.equals("The doctor with that id does not exist")
                || returnedMessage.equals("That specialization does not exist")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        } else if (returnedMessage.equals("The doctor does not have that specialization")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        }
    }

    @PatchMapping(value = "/{doctorId}/office")
    public ResponseEntity<?> changeDoctorOffice(@PathVariable UUID doctorId,
                                                @RequestParam int officeNumber) {
        String returnedMessage = doctorService.changeDoctorOffice(doctorId, officeNumber);
        if (returnedMessage.equals("The doctor with that id does not exist")
                || returnedMessage.equals("The office with that office number does not exist")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        } else if (returnedMessage.equals("That office is taken by other doctor")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        }
    }

    @GetMapping("/by-specialization")
    public ResponseEntity<List<Doctor>> getDoctorsBySpecialization(@RequestParam String name) {
        return new ResponseEntity<>(doctorService.getDoctorsBySpecialization(name), HttpStatus.OK);
    }

    @GetMapping("/without-office")
    public ResponseEntity<List<Doctor>> getDoctorsWithoutOffice() {
        return new ResponseEntity<>(doctorService.getDoctorsWithoutOffice(), HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchDoctors(@RequestParam String name) {
        return new ResponseEntity<>(doctorService.searchByName(name), HttpStatus.OK);
    }

    @GetMapping("/workload")
    public ResponseEntity<?> getWorkload(@RequestParam String start, @RequestParam String end) {
        Date sqlStart = Date.valueOf(LocalDate.parse(start));
        Date sqlEnd = Date.valueOf(LocalDate.parse(end));
        return new ResponseEntity<>(doctorService.getWorkload(sqlStart, sqlEnd), HttpStatus.OK);
    }

    @GetMapping("/{doctorId}/agenda")
    public ResponseEntity<?> getAgenda(@PathVariable UUID doctorId, @RequestParam String date) {
        Date sqlDate = Date.valueOf(LocalDate.parse(date));
        Object result = doctorService.getAgenda(doctorId, sqlDate);
        if (result instanceof String message) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<?> getOneDoctor(@PathVariable("id") UUID id) {
        Optional<Doctor> doctor = doctorService.getOneDoctor(id);
        return new ResponseEntity<>(doctor, HttpStatus.OK);
    }
}
