package pe.utp.puntadaexacta.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.utp.puntadaexacta.domain.repository.*;
import pe.utp.puntadaexacta.api.dto.Responses.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Service @RequiredArgsConstructor @Transactional(readOnly=true)
public class DashboardService {
    private final TrabajadorRepository trabajadorRepo;
    private final ProduccionRepository produccionRepo;
    private final AdelantoRepository adelantoRepo;
    public Dashboard obtener() {
        LocalDate hoy=CalendarioTaller.hoy();LocalDate lunes=CalendarioTaller.lunes(hoy);
        var registros=produccionRepo.findTop10ByOrderByIdDesc();
        BigDecimal produccion=produccionRepo.findByPagoIsNullAndFechaProduccionBetween(lunes,hoy).stream()
            .map(x->x.calcularImporte()).reduce(BigDecimal.ZERO,BigDecimal::add).setScale(2);
        BigDecimal adelantos=adelantoRepo.findByPagoIsNull().stream().map(x->x.getMonto())
            .reduce(BigDecimal.ZERO,BigDecimal::add).setScale(2);
        return new Dashboard(trabajadorRepo.countByActivoTrue(),produccion,adelantos,
            CalendarioTaller.sabado(hoy),registros.stream().map(ProduccionDto::of).toList());
    }
}
