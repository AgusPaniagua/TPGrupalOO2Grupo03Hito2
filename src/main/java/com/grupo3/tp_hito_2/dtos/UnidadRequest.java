package com.grupo3.tp_hito_2.dtos;import com.grupo3.tp_hito_2.entities.TipoUnidad;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class UnidadRequest {

    @NotNull
    private String nombre;

    @NotNull @Positive
    private double superficie;

    @NotBlank @Size(min = 10, max = 10, message = "El código debe tener exactamente 10 caracteres")
    private String codigoUnico;

    @NotNull
    private Long festivalId;

    @NotNull
    private Integer responsableId;

    @NotNull
    private TipoUnidad tipo;

    // Solo FOOD_TRUCK
    private String patente;
    private Boolean conexionElectrica;

    // Solo PUESTO_DESARMABLE
    private Integer cantidadDeCarpas;
    private Integer tiempo;
}
