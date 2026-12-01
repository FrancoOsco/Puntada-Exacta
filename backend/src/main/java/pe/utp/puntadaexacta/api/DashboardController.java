package pe.utp.puntadaexacta.api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pe.utp.puntadaexacta.service.DashboardService;
import pe.utp.puntadaexacta.api.dto.Responses.Dashboard;
@RestController @RequestMapping("/api/dashboard") @RequiredArgsConstructor
public class DashboardController {
    private final DashboardService servicio;
    @GetMapping public Dashboard obtener(){return servicio.obtener();}
}
