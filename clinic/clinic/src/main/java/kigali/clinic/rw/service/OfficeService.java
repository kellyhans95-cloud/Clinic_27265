package kigali.clinic.rw.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.repository.OfficeRepository;

@Service 
public class OfficeService {
    

     @Autowired 
   private OfficeRepository officeRepo;

   public String saveOffice(Office office){

      Optional<Office> getOneOffice = officeRepo.findByOfficeNumber(office.getOfficeNumber());
      if(getOneOffice.isPresent()){
          return "Office with this number "+office.getOfficeNumber()+ " already exists";
      }
      officeRepo.save(office);
      return "saved successfully";
   }
   

   public String deleteOneOffice(UUID officeId){

      Optional<Office> getOneOffice = officeRepo.findById(officeId);

      if(getOneOffice.isPresent()){
            officeRepo.deleteById(getOneOffice.get().getId());

            return "Office with this number "+officeId+ " is deleted successfully";
      }else{
        return "we don't have office with that office Number "+officeId;
      }
      
   }

  public String updateOffice(UUID officeId, Office updatedOffice){

    Optional<Office> existingOfficeOpt = officeRepo.findById(officeId);

    if(existingOfficeOpt.isEmpty()){
        return "we don't have office with that id " + officeId;
    }

    Office office = existingOfficeOpt.get();

    if(updatedOffice.getName() != null){
        office.setName(updatedOffice.getName());
    }
    if(updatedOffice.getOfficeNumber() != 0){
        office.setOfficeNumber(updatedOffice.getOfficeNumber());
    }

    officeRepo.save(office);
    return "Office with this id " + officeId + " is updated successfully";
}

    public Optional<Office> getOneOffice(UUID officeId){
        return officeRepo.findById(officeId);
    }

    public Iterable<Office> getAllOffices(){
        return officeRepo.findAll();
    }

    public Object getBusiestOffice() {
        List<Object[]> rows = officeRepo.findBusiestOffices(PageRequest.of(0, 1));
        if (rows.isEmpty()) {
            return "No appointments yet";
        }
        return rows.get(0);
    }

    public List<Office> getFreeOffices() {
        return officeRepo.findFreeOffices();
    }

}
