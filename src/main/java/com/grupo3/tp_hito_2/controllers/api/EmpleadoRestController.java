package com.grupo3.tp_hito_2.controllers.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.grupo3.tp_hito_2.dtos.EmpleadoRequest;
import com.grupo3.tp_hito_2.dtos.EmpleadoResponseDTO;
import com.grupo3.tp_hito_2.entities.TipoStaff;
import com.grupo3.tp_hito_2.services.IEmpleadoApiService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/empleados")
@Tag(name = "Empleados", description = "Alta y búsqueda de empleados (cocineros y cajeros)")
public class EmpleadoRestController {

    private final IEmpleadoApiService empleadoApiService;

    public EmpleadoRestController(IEmpleadoApiService empleadoApiService) {
        this.empleadoApiService = empleadoApiService;
    }

    @Operation(summary = "Dar de alta un empleado",
            description = "Crea un COCINERO o un CAJERO asignado a una unidad de venta existente. "
                    + "Genera su usuario (el email) con rol EMPLEADO y le envía la contraseña por mail.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Empleado creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos (menor de edad, faltan campos del tipo, turno inválido)"),
            @ApiResponse(responseCode = "404", description = "Unidad de venta no encontrada"),
            @ApiResponse(responseCode = "409", description = "DNI o email ya existentes"),
            @ApiResponse(responseCode = "502", description = "No se pudo enviar el mail con las credenciales")
    })
    @PostMapping
    public ResponseEntity<EmpleadoResponseDTO> crear(@Valid @RequestBody EmpleadoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(empleadoApiService.crear(request));
    }

    @Operation(summary = "Buscar empleados con filtros",
            description = "Todos los filtros son opcionales y se combinan con AND. "
                    + "Sin filtros devuelve todos los empleados, activos y dados de baja.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido")
    @ApiResponse(responseCode = "400", description = "Filtro inválido")
    @GetMapping
    public ResponseEntity<List<EmpleadoResponseDTO>> buscar(
            @Parameter(description = "ID del festival en el que trabaja") @RequestParam(required = false) Long festivalId,
            @Parameter(description = "ID de la unidad de venta") @RequestParam(required = false) Long unidadId,
            @Parameter(description = "Texto contenido en el nombre") @RequestParam(required = false) String nombre,
            @Parameter(description = "Texto contenido en el apellido") @RequestParam(required = false) String apellido,
            @Parameter(description = "COCINERO o CAJERO") @RequestParam(required = false) TipoStaff tipo,
            @Parameter(description = "Turno (solo cajeros): MAÑANA, TARDE o NOCHE") @RequestParam(required = false) String turno,
            @Parameter(description = "Texto contenido en la especialidad (solo cocineros)") @RequestParam(required = false) String especialidad,
            @Parameter(description = "Antigüedad mínima en años") @RequestParam(required = false) Integer antiguedadMinima,
            @Parameter(description = "true = en actividad, false = dados de baja") @RequestParam(required = false) Boolean activo) {
        return ResponseEntity.ok(empleadoApiService.filtrar(festivalId, unidadId, nombre, apellido,
                tipo, turno, especialidad, antiguedadMinima, activo));
    }
}
