package com.grupo3.tp_hito_2.dtos;

import java.time.LocalDate;

import com.grupo3.tp_hito_2.entities.TipoStaff;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Cuerpo del POST /api/empleados. Los campos de turno / especialidad / plus dependen del tipo.
@Getter @Setter @NoArgsConstructor
public class EmpleadoRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Schema(example = "Lucía")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Schema(example = "Fernández")
    private String apellido;

    @NotNull(message = "El DNI es obligatorio")
    @Positive(message = "El DNI debe ser positivo")
    @Schema(example = "40123456")
    private Integer dni;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Formato de email inválido")
    @Size(max = 45, message = "El email no puede superar los 45 caracteres")
    @Schema(description = "Será el usuario con el que el empleado inicia sesión", example = "lucia.fernandez@epicentro.com")
    private String email;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser pasada")
    @Schema(description = "Formato yyyy-MM-dd. El empleado debe ser mayor de edad", example = "1995-04-12")
    private LocalDate fechaDeNacimiento;

    @NotNull(message = "El sueldo base es obligatorio")
    @Positive(message = "El sueldo debe ser positivo")
    @Schema(example = "800000")
    private Double sueldoBase;

    @NotNull(message = "El tipo de empleado es obligatorio")
    private TipoStaff tipo;

    @NotNull(message = "La unidad de venta es obligatoria")
    @Schema(description = "ID de la unidad de venta a la que se asigna el empleado", example = "1")
    private Long unidadDeVentaId;

    // Solo CAJERO
    @Schema(description = "Solo CAJERO: MAÑANA, TARDE o NOCHE", example = "NOCHE")
    private String turnoDeTrabajo;

    // Solo COCINERO
    @Schema(description = "Solo COCINERO", example = "Parrillero")
    private String especialidad;

    @Positive(message = "El plus debe ser positivo")
    @Schema(description = "Solo COCINERO: plus fijo por categoría", example = "150000")
    private Integer plusFijo;
}
