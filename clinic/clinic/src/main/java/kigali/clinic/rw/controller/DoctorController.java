package kigali.clinic.rw.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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

    @PutMapping(value = "/{doctorId}/specialization/{specializationId}")
    public ResponseEntity<?> assignSpecialization(@PathVariable UUID doctorId,
                                                  @PathVariable UUID specializationId) {
        String returnedMessage = doctorService.assignSpecializationToDoctor(doctorId, specializationId);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    @GetMapping("/by-specialization")
    public ResponseEntity<List<Doctor>> getDoctorsBySpecialization(@RequestParam String name) {
        return new ResponseEntity<>(doctorService.getDoctorsBySpecialization(name), HttpStatus.OK);
    }

    @GetMapping("/without-office")
    public ResponseEntity<List<Doctor>> getDoctorsWithoutOffice() {
        return new ResponseEntity<>(doctorService.getDoctorsWithoutOffice(), HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<?> getOneDoctor(@PathVariable("id") UUID id) {
        Optional<Doctor> doctor = doctorService.getOneDoctor(id);
        return new ResponseEntity<>(doctor, HttpStatus.OK);
    }
}
