package pe.utp.puntadaexacta.service;
import pe.utp.puntadaexacta.domain.entity.*;
import java.math.BigDecimal;
import java.util.List;
public final class PagoCalculadora {
    private PagoCalculadora() { }
    public static BigDecimal totalProduccion(List<Produccion> registros) {
        return registros.stream().map(Produccion::calcularImporte).reduce(BigDecimal.ZERO,BigDecimal::add).setScale(2);
    }
    public static BigDecimal totalAdelantos(List<Adelanto> adelantos) {
        return adelantos.stream().map(Adelanto::getMonto).reduce(BigDecimal.ZERO,BigDecimal::add).setScale(2);
    }
    public static BigDecimal neto(BigDecimal ganado,BigDecimal adelantos) { return ganado.subtract(adelantos).setScale(2); }
}
