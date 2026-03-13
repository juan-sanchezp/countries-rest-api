package co.edu.unicauca.asae.core.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.unicauca.asae.core.model.Country;
import co.edu.unicauca.asae.core.repository.CountryRepository;

@Service
public class CountryServiceImpl implements ICountryService {

    @Autowired
    private CountryRepository servicioAccesoBDCountry;

    @Autowired
    private CountryLoaderService countryLoaderService;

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

    @Override
    public Country fetchAndSave(String name) {

        // Buscar país en la API
        Country country = countryLoaderService.cargarPaisPorNombre(name);

        // Validar si no se encontró
        if (country == null) {
            throw new RuntimeException("País no encontrado en la API");
        }

        // Guardar en la base de datos
        return servicioAccesoBDCountry.save(country);
    }

    @Override
    @Transactional
    public List<Country> cargarPaisesDesdeApi() {

        List<Country> paises = countryLoaderService.cargarPaisesDesdeApi();

        if (paises == null || paises.isEmpty()) {
            throw new RuntimeException("No se pudieron cargar países desde la API");
        }

        Iterable<Country> guardados = servicioAccesoBDCountry.saveAll(paises);

        List<Country> lista = new ArrayList<>();
        guardados.forEach(lista::add);

        return lista;
    }
}