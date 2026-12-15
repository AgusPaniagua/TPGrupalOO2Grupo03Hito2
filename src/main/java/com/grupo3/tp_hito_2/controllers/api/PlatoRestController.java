package com.grupo3.tp_hito_2.controllers.api;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.grupo3.tp_hito_2.dtos.PlatoDTO;
import com.grupo3.tp_hito_2.services.IPlatoService;

import jakarta.validation.Valid;
@RestController
@RequestMapping("/api/platos")
public class PlatoRestController {
     private final IPlatoService platoService;

    public PlatoRestController(IPlatoService platoService) {
        this.platoService = platoService;
    }

    @PostMapping
    public ResponseEntity<PlatoDTO> crear(@Valid @RequestBody PlatoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(platoService.crear(dto));
    }

    @GetMapping
    public ResponseEntity<List<PlatoDTO>> filtrar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Double precioMin,
            @RequestParam(required = false) Double precioMax) {
        return ResponseEntity.ok(platoService.filtrar(nombre, precioMin, precioMax));
    }
}
