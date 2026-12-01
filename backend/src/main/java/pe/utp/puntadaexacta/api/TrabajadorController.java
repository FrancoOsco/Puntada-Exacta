package pe.utp.puntadaexacta.api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import pe.utp.puntadaexacta.service.TrabajadorService;
import pe.utp.puntadaexacta.api.dto.Requests;
import pe.utp.puntadaexacta.api.dto.Responses.TrabajadorDto;
import java.util.List;
@RestController @RequestMapping("/api/trabajadores") @RequiredArgsConstructor
public class TrabajadorController {
    private final TrabajadorService servicio;
    @GetMapping public List<TrabajadorDto> listar() { return servicio.listar(); }
    @GetMapping("/{id}") public TrabajadorDto obtener(@PathVariable Long id) { return servicio.obtener(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public TrabajadorDto crear(@Valid @RequestBody Requests.Trabajador input) {return servicio.crear(input);}
    @PutMapping("/{id}") public TrabajadorDto actualizar(@PathVariable Long id,@Valid @RequestBody Requests.Trabajador input){return servicio.actualizar(id,input);}
    @PatchMapping("/{id}/estado") public TrabajadorDto estado(@PathVariable Long id,@Valid @RequestBody Requests.Estado input){return servicio.cambiarEstado(id,input.activo());}
}
