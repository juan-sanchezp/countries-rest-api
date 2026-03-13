package co.edu.unicauca.asae.core.repository;

import org.springframework.data.repository.CrudRepository;

import co.edu.unicauca.asae.core.model.Country;



public interface CountryRepository extends  CrudRepository<Country, Integer>{
   
    //search by common name
    Country findByNombreComun(String nombreComun);
}
