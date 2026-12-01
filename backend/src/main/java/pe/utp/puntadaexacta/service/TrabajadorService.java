package pe.utp.puntadaexacta.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.utp.puntadaexacta.domain.entity.*;
import pe.utp.puntadaexacta.domain.repository.*;
import pe.utp.puntadaexacta.api.dto.Requests;
import pe.utp.puntadaexacta.api.dto.Responses.TrabajadorDto;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrabajadorService {
    private final TrabajadorRepository repo;
    private final TallerRepository tallerRepo;
    private final CargoRepository cargoRepo;

    @Transactional(readOnly = true)
    public List<TrabajadorDto> listar() {
        return repo.findAll().stream().map(TrabajadorDto::of).toList();
    }

    @Transactional(readOnly = true)
    public TrabajadorDto obtener(Long id) {
        return TrabajadorDto.of(repo.findById(id).orElseThrow(() -> new NoEncontradoException("Trabajador")));
    }

    @Transactional
    public TrabajadorDto crear(Requests.Trabajador input) {
        if (repo.findByDni(input.dni()).isPresent()) throw new NegocioException("El DNI ya está registrado");
        Trabajador t = new Trabajador();
        asignar(t, input);
        return TrabajadorDto.of(repo.save(t));
    }

    @Transactional
    public TrabajadorDto actualizar(Long id, Requests.Trabajador input) {
        Trabajador t = repo.bloquearPorId(id).orElseThrow(() -> new NoEncontradoException("Trabajador"));
        repo.findByDni(input.dni()).filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new NegocioException("El DNI pertenece a otro trabajador");
                });
        asignar(t, input);
        return TrabajadorDto.of(t);
    }

    @Transactional
    public TrabajadorDto cambiarEstado(Long id, boolean activo) {
        Trabajador t = repo.bloquearPorId(id).orElseThrow(() -> new NoEncontradoException("Trabajador"));
        t.setActivo(activo);
        return TrabajadorDto.of(t);
    }

    private void asignar(Trabajador t, Requests.Trabajador input) {
        t.setTaller(tallerRepo.findById(input.tallerId()).orElseThrow(() -> new NoEncontradoException("Taller")));
        t.setCargo(cargoRepo.findById(input.cargoId()).orElseThrow(() -> new NoEncontradoException("Cargo")));
        t.setNombres(input.nombres().strip());
        t.setApellidos(input.apellidos().strip());
        t.setDni(input.dni());
        t.setTelefono(input.telefono());
        t.setFechaIngreso(input.fechaIngreso());
    }
}
