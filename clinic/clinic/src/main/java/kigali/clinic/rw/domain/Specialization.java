package kigali.clinic.rw.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import jakarta.persistence.ManyToMany;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity 
public class Specialization {

    @Id 
    @GeneratedValue (strategy = GenerationType.UUID)
     private UUID id;

     @Column (name="name")
     private String name;

     public String getName() {
         return name;
     }

     public void setName(String name) {
         this.name = name;
     }

     @ManyToMany(
         mappedBy = "specializations"
     )
    @JsonIgnoreProperties ("specializations")
     private List<Doctor> doctors = new ArrayList<>();

     public List<Doctor> getDoctors() {
         return doctors;
     }

     public void setDoctors(List<Doctor> doctors) {
         this.doctors = doctors;
     }

     public UUID getId() {
         return id;
     }
     public void setId(UUID id) {
         this.id = id;
     }

     @Override
     public boolean equals(Object obj) {
         if (this == obj) {
             return true;
         }
         if (obj == null || getClass() != obj.getClass()) {
             return false;
         }
         Specialization other = (Specialization) obj;
         return id != null && id.equals(other.id);
     }

     @Override
     public int hashCode() {
         return getClass().hashCode();
     }



}
