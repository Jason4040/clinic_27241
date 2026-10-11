package kigali.clinic.rw.service;

import java.util.Optional;
import org.springframework.data.domain.PageRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.OfficeRepository;
import java.util.List;

@Service 
public class OfficeService {
    

     @Autowired 
   private OfficeRepository officeRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

   public String saveOffice(Office office){
       Optional<Office> getOneOffice = officeRepo.findByOfficeNumber(office.getOfficeNumber());
       if(getOneOffice.isPresent()){
           return "Office with this number "+office.getOfficeNumber()+ " already exists";
       }
       officeRepo.save(office);
       return "saved successfully";
   }

   public List<Office> getAllOffices(){
       return officeRepo.findAll();
   }

    public Optional<Office> getOneOffice(int officeNumber) {

        return officeRepo.findByOfficeNumber(officeNumber);
    }



   public String deleteOneOffice(int officeNumber){

      Optional<Office> getOneOffice = officeRepo.findByOfficeNumber(officeNumber);

       if(getOneOffice.isPresent()){
           officeRepo.deleteById(getOneOffice.get().getId());

           return "Office with this number " + officeNumber
                   + " is deleted successfully";
       }else{
           return "We don't have office with that office Number "
                   + officeNumber;
       }
   }

    public String updateOffice(Office office) {

        Optional<Office> existingOffice =
                officeRepo.findByOfficeNumber   (office.getOfficeNumber());

        if (existingOffice.isEmpty()) {
            return "Office with number "
                    + office.getOfficeNumber()
                    + " does not exist";
        }

        Office officeToUpdate = existingOffice.get();

        officeToUpdate.setName(office.getName());

        officeRepo.save(officeToUpdate);

        return "Office updated successfully";
    }

    // C3: top row only (name, office number, appointment count); empty list = no appointments yet
    public List<Object[]> getBusiestOffice() {
        return appointmentRepo.findBusiestOffice(PageRequest.of(0, 1));
    }

    public List<Office> getFreeOffices() {
        return officeRepo.findFreeOffices();
    }


}
