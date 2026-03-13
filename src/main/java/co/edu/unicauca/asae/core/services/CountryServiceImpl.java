package co.edu.unicauca.asae.core.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import co.edu.unicauca.asae.core.modelo.Country;
import co.edu.unicauca.asae.core.repository.CountryRepository;



@Service
public class CountryServiceImpl implements ICountryService {

    @Autowired
    private CountryRepository servicioAccesoBDCountry;

    @Override
    @Transactional(readOnly = true)
    public List<Country> findAll() {
        return (List<Country>) servicioAccesoBDCountry.findAll();
    }

    @Override
    public Country save(Country objCountry) {
        return servicioAccesoBDCountry.save(objCountry);
    }

    @Override
    public Country findById(Integer id) {
        return servicioAccesoBDCountry.findById(id).orElse(null);
    }

    @Override
    public void delete(Integer id) {
        servicioAccesoBDCountry.deleteById(id);
    }


}