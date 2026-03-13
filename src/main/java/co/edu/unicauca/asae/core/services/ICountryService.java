package co.edu.unicauca.asae.core.services;

import java.util.List;

import co.edu.unicauca.asae.core.modelo.Country;



public interface ICountryService {

    List<Country> findAll();

    Country save(Country objCountry);

    Country findById(Integer id);

    void delete(Integer id);
}