package kigali.clinic.rw.service;


import java.util.List;
import java.util.UUID;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.SpecializationRepository;



@Service 
public class SpecializationService {

    @Autowired
    private SpecializationRepository specializationRepo;

    public String saveSpecialization (Specialization specialization){

        // check if we don't have specialization with that name
        Optional<Specialization> getOneSpecialization = specializationRepo.findByName(specialization.getName());
        if(getOneSpecialization.isPresent()){
            return "Specialization with this name "+specialization.getName()+ " already exists";
        }
        specializationRepo.save(specialization);
        return "saved successfully";
    }
    
    public String deleteOneSpecialization(UUID specializationId){

        Optional<Specialization> getOneSpecialization = specializationRepo.findById(specializationId);

        if(getOneSpecialization.isPresent()){
            specializationRepo.deleteById(getOneSpecialization.get().getId());

            return "Specialization with this id "+specializationId+ " is deleted successfully";
        }else{
          return "we don't have specialization with that id "+specializationId;
        }
        
    }
    

    public String updateSpecialization(UUID specializationId, Specialization updatedSpecialization){

    Optional<Specialization> existingSpecializationOpt = specializationRepo.findById(specializationId);

    if(existingSpecializationOpt.isEmpty()){
        return "we don't have specialization with that id " + specializationId;

    }

    Specialization specialization = existingSpecializationOpt.get();

    if(updatedSpecialization.getName() != null){
        specialization.setName(updatedSpecialization.getName());
    }


    specializationRepo.save(specialization);

    return "Specialization with this id "+specialization.getId()+ " is updated successfully";
    }

    public Optional<Specialization> getOneSpecialization(UUID specializationId){
        return specializationRepo.findById(specializationId);
    }

    public Iterable<Specialization> getAllSpecializations(){
        return specializationRepo.findAll();
    }

    public List<Specialization> getUnusedSpecializations() {
        return specializationRepo.findUnusedSpecializations();
    }

}
