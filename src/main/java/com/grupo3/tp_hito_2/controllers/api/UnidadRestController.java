package com.grupo3.tp_hito_2.controllers.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.grupo3.tp_hito_2.dtos.UnidadDeVentaDTO;
import com.grupo3.tp_hito_2.dtos.UnidadRequest;
import com.grupo3.tp_hito_2.services.implementation.UnidadApiService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
@RestController
@RequestMapping("/api/unidades")
@Tag(name="Unidad de venta", description = "Alta y busqueda de unidades de venta")
public class UnidadRestController {

    private  final  UnidadApiService unidadApiService;

    public UnidadRestController(UnidadApiService unidadApiService){
        this.unidadApiService=unidadApiService;
    }
    @Operation(summary = "Crear una unidad de venta",
            description = "Crea un FOOD_TRUCK o un PUESTO_DESARMABLE asociado a un festival y a un responsable existentes")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Unidad creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Festival o responsable no encontrado"),
            @ApiResponse(responseCode = "409", description = "Código único o patente ya existentes")
    })

    @PostMapping
    public ResponseEntity<UnidadDeVentaDTO> crear(@Valid @RequestBody UnidadRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(unidadApiService.crear(request));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}




