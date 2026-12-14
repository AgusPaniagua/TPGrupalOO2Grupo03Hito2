package com.grupo3.tp_hito_2.services.implementation;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.grupo3.tp_hito_2.dtos.UnidadDeVentaDTO;
import com.grupo3.tp_hito_2.dtos.UnidadRequest;
import com.grupo3.tp_hito_2.entities.*;
import com.grupo3.tp_hito_2.repositories.*;
import com.grupo3.tp_hito_2.services.IUnidadDeVentaService;

import java.util.List;

@Service
public class UnidadApiService {

    private final IUnidadDeVentaRepository unidadRepository;
    private final IFestivalRepository festivalRepository;
    private final IUserRepository userRepository;
    private final IUnidadDeVentaService unidadService;

    public UnidadApiService(IUnidadDeVentaRepository unidadRepository,
                            IFestivalRepository festivalRepository,
                            IUserRepository userRepository,
                            IUnidadDeVentaService unidadService) {
        this.unidadRepository = unidadRepository;
        this.festivalRepository = festivalRepository;
        this.userRepository = userRepository;
        this.unidadService = unidadService;
    }

    @Transactional
    public UnidadDeVentaDTO crear(UnidadRequest req) {
        Festival festival = festivalRepository.findById(req.getFestivalId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Festival no encontrado"));
        User responsable = userRepository.findById(req.getResponsableId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Responsable no encontrado"));

        boolean tieneRol = responsable.getUserRoles().stream()
                .anyMatch(r -> Rol.RESPONSABLE.name().equals(r.getRole()));
        if (!tieneRol) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario no tiene rol RESPONSABLE");
        }
        if (unidadRepository.findByCodigoUnico(req.getCodigoUnico()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una unidad con ese código único");
        }

        UnidadDeVenta unidad;
        if (req.getTipo() == TipoUnidad.FOOD_TRUCK) {
            if (req.getPatente() == null || req.getPatente().isBlank() || req.getConexionElectrica() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Un FOOD_TRUCK requiere patente y conexionElectrica");
            }
            unidad = new FoodTruck(req.getNombre(), req.getSuperficie(), req.getCodigoUnico(),
                    festival, responsable, req.getPatente(), req.getConexionElectrica());
        } else {
            if (req.getCantidadDeCarpas() == null || req.getTiempo() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Un PUESTO_DESARMABLE requiere cantidadDeCarpas y tiempo");
            }
            unidad = new PuestoDesarmable(req.getNombre(), req.getSuperficie(), req.getCodigoUnico(),
                    festival, responsable, req.getCantidadDeCarpas(), req.getTiempo());
        }

        try {
            unidad = unidadRepository.save(unidad);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Código único o patente ya existentes");
        }
        return unidadService.convertirADTO(unidad);
    }
    //--------------------------GET END POINT HITO 3--------------------------------
    @Transactional(readOnly = true)
    public List<UnidadDeVentaDTO> filtrar(Long festivalId, String nombre,
                                          Double superficieMin, Double superficieMax) {
        return unidadRepository.filtrar(festivalId, nombre, superficieMin, superficieMax)
                .stream().map(unidadService::convertirADTO).toList();
    }
}
