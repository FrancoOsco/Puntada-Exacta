package pe.utp.puntadaexacta.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.utp.puntadaexacta.domain.entity.*;
import pe.utp.puntadaexacta.domain.repository.*;
import pe.utp.puntadaexacta.api.dto.Requests;
import pe.utp.puntadaexacta.api.dto.Responses.TarifaDto;
import java.util.List;
@Service @RequiredArgsConstructor
public class TarifaService {
    private final TarifaRepository repo;
    private final PrendaRepository prendaRepo;
    private final OperacionRepository operacionRepo;
    @Transactional(readOnly=true)
    public List<TarifaDto> listar() { return repo.findAll().stream().map(TarifaDto::of).toList(); }
    @Transactional
    public TarifaDto crear(Requests.Tarifa input) {
        if(repo.existsByPrenda_IdAndOperacion_Id(input.prendaId(),input.operacionId()))
            throw new NegocioException("Ya existe una tarifa para la prenda y operación");
        Tarifa t=new Tarifa();
        t.setPrenda(prendaRepo.findById(input.prendaId()).orElseThrow(()->new NoEncontradoException("Prenda")));
        t.setOperacion(operacionRepo.findById(input.operacionId()).orElseThrow(()->new NoEncontradoException("Operación")));
        t.setPrecioUnitario(input.precioUnitario());
        return TarifaDto.of(repo.save(t));
    }
    @Transactional
    public TarifaDto actualizarPrecio(Long id,Requests.ActualizarTarifa input) {
        Tarifa t=repo.findById(id).orElseThrow(()->new NoEncontradoException("Tarifa"));
        t.setPrecioUnitario(input.precioUnitario()); return TarifaDto.of(t);
    }
    @Transactional
    public TarifaDto cambiarEstado(Long id,boolean activo) {
        Tarifa t=repo.findById(id).orElseThrow(()->new NoEncontradoException("Tarifa"));
        t.setActivo(activo); return TarifaDto.of(t);
    }
}
