package pe.utp.puntadaexacta.api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pe.utp.puntadaexacta.service.CatalogoService;
import pe.utp.puntadaexacta.api.dto.Responses.Catalogo;
import java.util.List;
@RestController @RequestMapping("/api/catalogos") @RequiredArgsConstructor
public class CatalogoController {
    private final CatalogoService servicio;
    @GetMapping("/talleres") public List<Catalogo> talleres(){return servicio.talleres();}
    @GetMapping("/cargos") public List<Catalogo> cargos(){return servicio.cargos();}
    @GetMapping("/prendas") public List<Catalogo> prendas(){return servicio.prendas();}
    @GetMapping("/operaciones") public List<Catalogo> operaciones(){return servicio.operaciones();}
}
