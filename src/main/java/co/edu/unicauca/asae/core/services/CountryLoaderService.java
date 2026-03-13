package co.edu.unicauca.asae.core.services;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import co.edu.unicauca.asae.core.model.Country;
import co.edu.unicauca.asae.core.repository.CountryRepository;

@Service
public class CountryLoaderService {

    private static final String API_URL = "https://restcountries.com/v3.1/all?fields=name,capital,population,region,languages";

    private static final String API_BY_NAME_URL =
        "https://restcountries.com/v3.1/name/{name}?fields=name,capital,population,region,languages";
        
    @Autowired
    private CountryRepository countryRepository;

    // Sin @Autowired, instancia directa
    private RestTemplate restTemplate = new RestTemplate();

    // ─── DTOs internos ────────────────────────────────────────────────────────

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class CountryApiDTO {
        public NameDTO name;
        public List<String> capital;
        public String region;
        public int population;

        @JsonIgnoreProperties(ignoreUnknown = true)
        static class NameDTO {
            public String common;
            public String official;
        }
    }

    // ─── Lógica principal ─────────────────────────────────────────────────────

    public List<Country> cargarPaisesDesdeApi() {
        CountryApiDTO[] response = restTemplate.getForObject(API_URL, CountryApiDTO[].class);

        Arrays.stream(response)
                .map(this::mapToEntity)
                .forEach(countryRepository::save);

        return (List<Country>) countryRepository.findAll();
    }

    private Country mapToEntity(CountryApiDTO dto) {
        Country country = new Country();

        country.setNombreComun(dto.name.common);
        country.setNombreOficial(dto.name.official);
        country.setCapital(dto.capital != null && !dto.capital.isEmpty()
                ? dto.capital.get(0)
                : "");
        country.setRegion(dto.region);
        country.setPoblacion(dto.population);

        return country;
    }

    public Country cargarPaisPorNombre(String name) {
        try {
            CountryApiDTO[] response = restTemplate.getForObject(API_BY_NAME_URL, CountryApiDTO[].class, name);

            if (response == null || response.length == 0) return null;

            return mapToEntity(response[0]);

        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

}