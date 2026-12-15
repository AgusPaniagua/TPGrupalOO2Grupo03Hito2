package com.grupo3.tp_hito_2.dtos;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Respuesta de la API REST de empleados (POST y GET).
// turnoDeTrabajo solo viene para cajeros; especialidad y plusFijo solo para cocineros.
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmpleadoResponseDTO {
    private Long idStaff;
    private String nombre;
    private String apellido;
    private int dni;
    private String email;
    private String tipo;
    private String turnoDeTrabajo;
    private String especialidad;
    private Integer plusFijo;
    private LocalDate fechaDeNacimiento;
    private LocalDate fechaDeIngreso;
    private int antiguedad;
    private double sueldoBase;
    private boolean activo;
    private Long idUnidadDeVenta;
    private Long idFestival;
}
