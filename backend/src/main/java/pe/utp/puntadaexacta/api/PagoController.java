package pe.utp.puntadaexacta.api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.validation.Valid;
import pe.utp.puntadaexacta.service.PagoService;
import pe.utp.puntadaexacta.api.dto.Requests;
import pe.utp.puntadaexacta.api.dto.Responses.*;
import java.time.LocalDate;
import java.util.List;
@RestController @RequestMapping("/api/pagos") @RequiredArgsConstructor
public class PagoController {
    private final PagoService servicio;
    @GetMapping("/preview") public DesglosePago preview(@RequestParam Long trabajadorId,
      @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde,
      @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta){
        return servicio.previsualizar(trabajadorId,desde,hasta);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public PagoDto confirmar(@Valid @RequestBody Requests.Cierre input){return servicio.confirmar(input);}
    @GetMapping public List<PagoDto> listar(@RequestParam(required=false) Long trabajadorId){return servicio.listar(trabajadorId);}
    @GetMapping("/{id}") public PagoDto obtener(@PathVariable Long id){return servicio.obtener(id);}
    @GetMapping(value="/{id}/boleta",produces=MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> boleta(@PathVariable Long id){
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=boleta_" + id + ".pdf").contentType(MediaType.APPLICATION_PDF)
            .body(servicio.descargarBoleta(id));
    }
    @PostMapping("/{id}/regenerar-boleta")
    public PagoDto regenerar(@PathVariable Long id){return servicio.regenerarBoleta(id);}
}
