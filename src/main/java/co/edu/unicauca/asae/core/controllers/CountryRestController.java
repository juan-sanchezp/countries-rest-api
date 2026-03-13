package co.edu.unicauca.asae.core.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.annotation.*;

import co.edu.unicauca.asae.core.model.Country;
import co.edu.unicauca.asae.core.services.CountryLoaderService;
import co.edu.unicauca.asae.core.services.ICountryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;

@Tag(name = "Countries", description = "API para la gestión de países")
@RestController
@RequestMapping("/api")
public class CountryRestController {

    @Autowired
    private ICountryService countryService;

    @Operation(summary = "Cargar países desde API externa", description = "Carga automáticamente países desde una API externa y los guarda en la base de datos")
    @ApiResponse(responseCode = "200", description = "Países cargados correctamente")
    @PostMapping("/countries/cargar")
    public ResponseEntity<?> cargarPaises() {

        Map<String, Object> response = new HashMap<>();

        try {

            List<Country> paises = countryService.cargarPaisesDesdeApi();

            response.put("mensaje", "Países cargados con éxito");
            response.put("total", paises.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put("mensaje", "Error al cargar los países desde API externa");
            response.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(summary = "Buscar un unico país por nombre y guardarlo en la bd", description = "Consulta un país por su nombre desde una API externa y lo guarda en la base de datos")
    @ApiResponse(responseCode = "200", description = "País encontrado y guardado correctamente")
    @ApiResponse(responseCode = "404", description = "País no encontrado en la API externa")
    @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    @PostMapping("/countries/fetch/{name}")
    public ResponseEntity<Country> fetchAndSave(
            @Parameter(description = "Nombre del país a buscar", example = "colombia") @PathVariable String name) {

        Country country = countryService.fetchAndSave(name);

        return ResponseEntity.ok(country);
    }

    @Operation(summary = "Listar países", description = "Obtiene una lista completa de todos los países registrados en el sistema")
    @ApiResponse(responseCode = "200", description = "Lista de países obtenida correctamente")
    @GetMapping("/countries")
    public List<Country> index() {
        return countryService.findAll();
    }

    @Operation(summary = "Buscar país por ID", description = "Obtiene la información de un país específico utilizando su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "País encontrado", content = @Content(schema = @Schema(implementation = Country.class))),
            @ApiResponse(responseCode = "404", description = "País no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/countries/{id}")
    public ResponseEntity<?> show(
            @Parameter(description = "ID del país", example = "1") @PathVariable Integer id) {

        Country country = null;
        Map<String, Object> response = new HashMap<>();

        try {
            country = countryService.findById(id);
        } catch (DataAccessException e) {

            response.put("mensaje", "Error al consultar la base de datos");
            response.put("error", e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        if (country == null) {

            response.put("mensaje", "El país con ID " + id + " no existe");

            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(country, HttpStatus.OK);
    }

    @Operation(summary = "Crear país", description = "Registra un nuevo país en la base de datos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "País creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "500", description = "Error interno")
    })
    @PostMapping("/countries")
    public ResponseEntity<?> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Objeto país a crear", required = true, content = @Content(schema = @Schema(implementation = Country.class))) @Valid @RequestBody Country country,
            BindingResult result) {

        Map<String, Object> response = new HashMap<>();
        Country objCountry;

        if (result.hasErrors()) {

            List<String> listaErrores = new ArrayList<>();

            for (FieldError error : result.getFieldErrors()) {
                listaErrores.add("Campo " + error.getField() + " " + error.getDefaultMessage());
            }

            response.put("errors", listaErrores);

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        try {

            objCountry = countryService.save(country);

        } catch (DataAccessException e) {

            response.put("mensaje", "Error al insertar en la base de datos");
            response.put("error", e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>(objCountry, HttpStatus.OK);
    }

    @Operation(summary = "Actualizar país", description = "Actualiza los datos de un país existente mediante su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "País actualizado"),
            @ApiResponse(responseCode = "404", description = "País no encontrado")
    })
    @PutMapping("/countries/{id}")
    public ResponseEntity<?> update(
            @Valid @RequestBody Country country,
            BindingResult result,

            @Parameter(description = "ID del país a actualizar", example = "1") @PathVariable Integer id) {

        Country countryActual = countryService.findById(id);
        Country countryUpdated = null;

        Map<String, Object> response = new HashMap<>();

        if (countryActual == null) {

            response.put("mensaje", "El país con ID " + id + " no existe");

            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        try {

            countryUpdated = countryService.save(countryActual);

        } catch (DataAccessException e) {

            response.put("mensaje", "Error al actualizar el país");
            response.put("error", e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        response.put("mensaje", "País actualizado con éxito");
        response.put("country", countryUpdated);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Eliminar país", description = "Elimina un país utilizando su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "País eliminado"),
            @ApiResponse(responseCode = "500", description = "Error al eliminar")
    })
    @DeleteMapping("/countries/{id}")
    public ResponseEntity<?> delete(

            @Parameter(description = "ID del país a eliminar", example = "1") @PathVariable Integer id) {

        Map<String, Object> response = new HashMap<>();

        try {

            countryService.delete(id);

        } catch (DataAccessException e) {

            response.put("mensaje", "Error al eliminar el país");
            response.put("error", e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        response.put("mensaje", "País eliminado con éxito");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}