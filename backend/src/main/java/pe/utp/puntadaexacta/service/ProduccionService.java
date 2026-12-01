package pe.utp.puntadaexacta.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.utp.puntadaexacta.api.dto.Requests;
import pe.utp.puntadaexacta.api.dto.Responses.ProduccionDto;
import pe.utp.puntadaexacta.domain.entity.*;
import pe.utp.puntadaexacta.domain.repository.*;
import java.time.LocalDate;
import java.util.List;
@Service @RequiredArgsConstructor
public class ProduccionService {
    private final ProduccionRepository repo;
    private final TrabajadorRepository trabajadorRepo;
    private final TarifaRepository tarifaRepo;
    private final PagoSemanalRepository pagoRepo;
    @Transactional
    public ProduccionDto crear(Requests.Produccion input) {
        CalendarioTaller.validarFecha(input.fecha());
        Trabajador trabajador=trabajadorRepo.bloquearPorId(input.trabajadorId())
            .orElseThrow(()->new NoEncontradoException("Trabajador"));
        if(!trabajador.isActivo()) throw new NegocioException("El trabajador está inactivo");
        if(pagoRepo.existeCruce(trabajador.getId(),input.fecha(),input.fecha()))
            throw new NegocioException("No se puede registrar producción en un periodo ya cerrado");
        Tarifa tarifa=tarifaRepo.findById(input.tarifaId()).orElseThrow(()->new NoEncontradoException("Tarifa"));
        if(!tarifa.isActivo()) throw new NegocioException("La tarifa está inactiva");
        Produccion p=new Produccion(); p.setTrabajador(trabajador);p.setTarifa(tarifa);
        p.setFechaProduccion(input.fecha());p.setCantidad(input.cantidad());
        p.setPrecioAplicado(tarifa.getPrecioUnitario()); // precio histórico inmutable para este registro
        return ProduccionDto.of(repo.save(p));
    }
    @Transactional(readOnly=true)
    public List<ProduccionDto> listar(Long trabajadorId,LocalDate desde,LocalDate hasta) {
        return repo.findByTrabajador_IdAndFechaProduccionBetweenOrderByFechaProduccionDescIdDesc(trabajadorId,desde,hasta)
            .stream().map(ProduccionDto::of).toList();
    }
}
