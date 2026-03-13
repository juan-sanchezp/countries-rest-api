package co.edu.unicauca.asae.core.services;

import java.util.List;


import co.edu.unicauca.asae.core.model.Country;



public interface ICountryService {

    List<Country> findAll();

    Country save(Country objCountry);

    Country findById(Integer id);

    void delete(Integer id);

    Country fetchAndSave(String name);

    List<Country> cargarPaisesDesdeApi();
}