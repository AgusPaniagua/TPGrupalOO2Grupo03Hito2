package com.grupo3.tp_hito_2.services;

import java.util.List;

import com.grupo3.tp_hito_2.dtos.EmpleadoRequest;
import com.grupo3.tp_hito_2.dtos.EmpleadoResponseDTO;
import com.grupo3.tp_hito_2.entities.TipoStaff;

public interface IEmpleadoApiService {

    EmpleadoResponseDTO crear(EmpleadoRequest request);

    List<EmpleadoResponseDTO> filtrar(Long festivalId, Long unidadId, String nombre, String apellido,
                                      TipoStaff tipo, String turno, String especialidad,
                                      Integer antiguedadMinima, Boolean activo);
}
