package pe.utp.puntadaexacta.api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import pe.utp.puntadaexacta.service.TarifaService;
import pe.utp.puntadaexacta.api.dto.Requests;
import pe.utp.puntadaexacta.api.dto.Responses.TarifaDto;
import java.util.List;
@RestController @RequestMapping("/api/tarifas") @RequiredArgsConstructor
public class TarifaController {
    private final TarifaService servicio;
    @GetMapping public List<TarifaDto> listar(){return servicio.listar();}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public TarifaDto crear(@Valid @RequestBody Requests.Tarifa input){return servicio.crear(input);}
    @PutMapping("/{id}/precio") public TarifaDto precio(@PathVariable Long id,@Valid @RequestBody Requests.ActualizarTarifa input){return servicio.actualizarPrecio(id,input);}
    @PatchMapping("/{id}/estado") public TarifaDto estado(@PathVariable Long id,@Valid @RequestBody Requests.Estado input){return servicio.cambiarEstado(id,input.activo());}
}
