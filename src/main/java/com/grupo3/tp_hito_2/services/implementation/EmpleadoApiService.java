package com.grupo3.tp_hito_2.services.implementation;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import com.grupo3.tp_hito_2.dtos.EmpleadoRequest;
import com.grupo3.tp_hito_2.dtos.EmpleadoResponseDTO;
import com.grupo3.tp_hito_2.entities.Cajero;
import com.grupo3.tp_hito_2.entities.Cocinero;
import com.grupo3.tp_hito_2.entities.Rol;
import com.grupo3.tp_hito_2.entities.Staff;
import com.grupo3.tp_hito_2.entities.TipoStaff;
import com.grupo3.tp_hito_2.entities.UnidadDeVenta;
import com.grupo3.tp_hito_2.entities.User;
import com.grupo3.tp_hito_2.entities.UserRole;
import com.grupo3.tp_hito_2.helpers.StaffHelper;
import com.grupo3.tp_hito_2.repositories.IStaffRepository;
import com.grupo3.tp_hito_2.repositories.IUnidadDeVentaRepository;
import com.grupo3.tp_hito_2.repositories.IUserRepository;
import com.grupo3.tp_hito_2.services.IEmpleadoApiService;
import com.grupo3.tp_hito_2.utils.GeneradorPassword;

@Service
public class EmpleadoApiService implements IEmpleadoApiService {

    private static final int EDAD_MINIMA = 18;
    // Mismos turnos que ofrece el formulario web de empleados
    private static final Set<String> TURNOS = Set.of("MAÑANA", "TARDE", "NOCHE");

    private final IStaffRepository staffRepository;
    private final IUserRepository userRepository;
    private final IUnidadDeVentaRepository unidadRepository;
    private final PasswordEncoder passwordEncoder;
    private final GeneradorPassword generadorPassword;
    private final EmailService emailService;

    public EmpleadoApiService(IStaffRepository staffRepository, IUserRepository userRepository,
                              IUnidadDeVentaRepository unidadRepository, PasswordEncoder passwordEncoder,
                              GeneradorPassword generadorPassword, EmailService emailService) {
        this.staffRepository = staffRepository;
        this.userRepository = userRepository;
        this.unidadRepository = unidadRepository;
        this.passwordEncoder = passwordEncoder;
        this.generadorPassword = generadorPassword;
        this.emailService = emailService;
    }

    // ------------------------------ POST ------------------------------

    @Override
    @Transactional
    public EmpleadoResponseDTO crear(EmpleadoRequest req) {
        UnidadDeVenta unidad = unidadRepository.findById(req.getUnidadDeVentaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidad de venta no encontrada"));

        if (Period.between(req.getFechaDeNacimiento(), LocalDate.now()).getYears() < EDAD_MINIMA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El empleado debe tener al menos " + EDAD_MINIMA + " años");
        }

        String email = req.getEmail().trim().toLowerCase();
        if (staffRepository.findByDni(req.getDni()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un empleado con ese DNI");
        }
        if (userRepository.findByUsername(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está siendo usado");
        }

        Staff empleado = construirSegunTipo(req);
        empleado.setNombre(req.getNombre().trim());
        empleado.setApellido(req.getApellido().trim());
        empleado.setDni(req.getDni());
        empleado.setFechaDeNacimiento(req.getFechaDeNacimiento());
        empleado.setFechaDeIngreso(LocalDate.now());
        empleado.setSueldoBase(req.getSueldoBase());
        empleado.setActivo(true);
        empleado.setUnidadDeVenta(unidad);

        // Usuario de login con rol EMPLEADO y contraseña generada (igual que el alta web)
        String password = generadorPassword.generarPasword();
        User user = new User();
        user.setUsername(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);
        user.getUserRoles().add(new UserRole(user, Rol.EMPLEADO));
        empleado.setUser(user);

        Staff guardado = staffRepository.save(empleado);

        try {
            emailService.enviarCredenciales(email, guardado.getNombre(), password, false);
        } catch (IllegalStateException e) {
            // La excepción hace rollback: no queda un empleado cuyas credenciales nadie recibió
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "No se pudo enviar el mail con las credenciales; el empleado no fue creado");
        }
        return convertir(guardado);
    }

    private Staff construirSegunTipo(EmpleadoRequest req) {
        if (req.getTipo() == TipoStaff.CAJERO) {
            if (!StringUtils.hasText(req.getTurnoDeTrabajo())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un CAJERO requiere turnoDeTrabajo");
            }
            Cajero cajero = new Cajero();
            cajero.setTurnoDeTrabajo(normalizarTurno(req.getTurnoDeTrabajo()));
            return cajero;
        }
        if (!StringUtils.hasText(req.getEspecialidad()) || req.getPlusFijo() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Un COCINERO requiere especialidad y plusFijo");
        }
        Cocinero cocinero = new Cocinero();
        cocinero.setEspecialidad(req.getEspecialidad().trim());
        cocinero.setPlusFijo(req.getPlusFijo());
        return cocinero;
    }

    private String normalizarTurno(String turno) {
        String t = turno.trim().toUpperCase();
        if (t.equals("MANANA")) {
            t = "MAÑANA";
        }
        if (!TURNOS.contains(t)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Turno inválido: usar MAÑANA, TARDE o NOCHE");
        }
        return t;
    }

    // ------------------------------ GET ------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<EmpleadoResponseDTO> filtrar(Long festivalId, Long unidadId, String nombre, String apellido,
                                             TipoStaff tipo, String turno, String especialidad,
                                             Integer antiguedadMinima, Boolean activo) {
        if (antiguedadMinima != null && antiguedadMinima < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La antigüedad mínima no puede ser negativa");
        }

        // Filtros sobre atributos comunes: los resuelve la base de datos
        List<Staff> candidatos = staffRepository.filtrar(festivalId, unidadId,
                vacioANulo(nombre), vacioANulo(apellido), activo);

        // Filtros que dependen de la subclase (Cocinero / Cajero) o de la antigüedad calculada
        return candidatos.stream()
                .map(StaffHelper::real)
                .filter(s -> cumpleTipo(s, tipo))
                .filter(s -> cumpleTurno(s, turno))
                .filter(s -> cumpleEspecialidad(s, especialidad))
                .filter(s -> antiguedadMinima == null || s.getAntiguedad() >= antiguedadMinima)
                .map(this::convertir)
                .toList();
    }

    private boolean cumpleTipo(Staff s, TipoStaff tipo) {
        if (tipo == null) {
            return true;
        }
        return tipo == TipoStaff.COCINERO ? s instanceof Cocinero : s instanceof Cajero;
    }

    private boolean cumpleTurno(Staff s, String turno) {
        if (!StringUtils.hasText(turno)) {
            return true;
        }
        return s instanceof Cajero c && turno.trim().equalsIgnoreCase(c.getTurnoDeTrabajo());
    }

    private boolean cumpleEspecialidad(Staff s, String especialidad) {
        if (!StringUtils.hasText(especialidad)) {
            return true;
        }
        return s instanceof Cocinero c && c.getEspecialidad() != null
                && c.getEspecialidad().toLowerCase().contains(especialidad.trim().toLowerCase());
    }

    private String vacioANulo(String texto) {
        return StringUtils.hasText(texto) ? texto.trim() : null;
    }

    // ------------------------------ Mapeo ------------------------------

    private EmpleadoResponseDTO convertir(Staff staff) {
        Staff s = StaffHelper.real(staff);
        EmpleadoResponseDTO dto = EmpleadoResponseDTO.builder()
                .idStaff(s.getIdStaff())
                .nombre(s.getNombre())
                .apellido(s.getApellido())
                .dni(s.getDni())
                .fechaDeNacimiento(s.getFechaDeNacimiento())
                .fechaDeIngreso(s.getFechaDeIngreso())
                .antiguedad(s.getAntiguedad())
                .sueldoBase(s.getSueldoBase())
                .activo(s.isActivo())
                .build();
        if (s.getUser() != null) {
            dto.setEmail(s.getUser().getUsername());
        }
        if (s.getUnidadDeVenta() != null) {
            dto.setIdUnidadDeVenta(s.getUnidadDeVenta().getIdUnidadDeVenta());
            if (s.getUnidadDeVenta().getFestival() != null) {
                dto.setIdFestival(s.getUnidadDeVenta().getFestival().getIdFestival());
            }
        }
        if (s instanceof Cocinero c) {
            dto.setTipo(TipoStaff.COCINERO.name());
            dto.setEspecialidad(c.getEspecialidad());
            dto.setPlusFijo(c.getPlusFijo());
        } else if (s instanceof Cajero c) {
            dto.setTipo(TipoStaff.CAJERO.name());
            dto.setTurnoDeTrabajo(c.getTurnoDeTrabajo());
        }
        return dto;
    }
}
