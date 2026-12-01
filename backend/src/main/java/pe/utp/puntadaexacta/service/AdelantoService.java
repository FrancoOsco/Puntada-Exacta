package pe.utp.puntadaexacta.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.utp.puntadaexacta.api.dto.Requests;
import pe.utp.puntadaexacta.api.dto.Responses.AdelantoDto;
import pe.utp.puntadaexacta.domain.entity.*;
import pe.utp.puntadaexacta.domain.repository.*;
import java.util.List;
@Service @RequiredArgsConstructor
public class AdelantoService {
    private final AdelantoRepository repo;
    private final TrabajadorRepository trabajadorRepo;
    private final PagoSemanalRepository pagoRepo;
    @Transactional
    public AdelantoDto crear(Requests.Adelanto input) {
        CalendarioTaller.validarFecha(input.fecha());
        Trabajador trabajador=trabajadorRepo.bloquearPorId(input.trabajadorId())
            .orElseThrow(()->new NoEncontradoException("Trabajador"));
        if(!trabajador.isActivo()) throw new NegocioException("El trabajador está inactivo");
        var ultimo=pagoRepo.ultimoCierre(trabajador.getId());
        if(ultimo!=null && !input.fecha().isAfter(ultimo))
            throw new NegocioException("No se permite crear adelantos con fecha anterior o igual al último cierre");
        Adelanto a=new Adelanto();a.setTrabajador(trabajador);a.setFechaAdelanto(input.fecha());
        a.setMonto(input.monto());a.setMotivo(input.motivo());
        return AdelantoDto.of(repo.save(a));
    }
    @Transactional(readOnly=true)
    public List<AdelantoDto> listar(Long trabajadorId) {
        return repo.findByTrabajador_IdOrderByFechaAdelantoDescIdDesc(trabajadorId).stream().map(AdelantoDto::of).toList();
    }
}
