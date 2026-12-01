package pe.utp.puntadaexacta.api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import pe.utp.puntadaexacta.service.AdelantoService;
import pe.utp.puntadaexacta.api.dto.Requests;
import pe.utp.puntadaexacta.api.dto.Responses.AdelantoDto;
import java.util.List;
@RestController @RequestMapping("/api/adelantos") @RequiredArgsConstructor
public class AdelantoController {
    private final AdelantoService servicio;
    @GetMapping public List<AdelantoDto> listar(@RequestParam Long trabajadorId){return servicio.listar(trabajadorId);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public AdelantoDto crear(@Valid @RequestBody Requests.Adelanto input){return servicio.crear(input);}
}
