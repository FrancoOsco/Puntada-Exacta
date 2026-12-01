package pe.utp.puntadaexacta.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.utp.puntadaexacta.api.dto.Responses.Catalogo;
import pe.utp.puntadaexacta.domain.repository.*;
import java.util.List;
@Service @RequiredArgsConstructor @Transactional(readOnly=true)
public class CatalogoService {
    private final TallerRepository tallerRepo;
    private final CargoRepository cargoRepo;
    private final PrendaRepository prendaRepo;
    private final OperacionRepository operacionRepo;
    public List<Catalogo> talleres() { return tallerRepo.findAll().stream().map(x->new Catalogo(x.getId(),x.getRazonSocial())).toList(); }
    public List<Catalogo> cargos() { return cargoRepo.findAll().stream().map(x->new Catalogo(x.getId(),x.getNombreCargo())).toList(); }
    public List<Catalogo> prendas() { return prendaRepo.findAll().stream().map(x->new Catalogo(x.getId(),x.getNombrePrenda())).toList(); }
    public List<Catalogo> operaciones() { return operacionRepo.findAll().stream().map(x->new Catalogo(x.getId(),x.getNombreOperacion())).toList(); }
}
