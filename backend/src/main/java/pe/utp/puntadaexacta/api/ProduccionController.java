package pe.utp.puntadaexacta.api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.validation.Valid;
import pe.utp.puntadaexacta.service.ProduccionService;
import pe.utp.puntadaexacta.api.dto.Requests;
import pe.utp.puntadaexacta.api.dto.Responses.ProduccionDto;
import java.time.LocalDate;
import java.util.List;
@RestController @RequestMapping("/api/producciones") @RequiredArgsConstructor
public class ProduccionController {
    private final ProduccionService servicio;
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ProduccionDto crear(@Valid @RequestBody Requests.Produccion input){return servicio.crear(input);}
    @GetMapping public List<ProduccionDto> listar(@RequestParam Long trabajadorId,
       @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde,
       @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta){
        return servicio.listar(trabajadorId,desde,hasta);
    }
}
