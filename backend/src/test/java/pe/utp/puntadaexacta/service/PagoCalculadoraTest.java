package pe.utp.puntadaexacta.service;
import org.junit.jupiter.api.Test;
import pe.utp.puntadaexacta.domain.entity.*;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class PagoCalculadoraTest {
    @Test void importeYDescuentoConDecimales() {
        Produccion produccion=new Produccion();produccion.setCantidad(80);
        produccion.setPrecioAplicado(new BigDecimal("1.50"));
        Adelanto adelanto=new Adelanto();adelanto.setMonto(new BigDecimal("20.00"));
        BigDecimal ganado=PagoCalculadora.totalProduccion(List.of(produccion));
        assertEquals(new BigDecimal("120.00"),ganado);
        assertEquals(new BigDecimal("100.00"),PagoCalculadora.neto(ganado,PagoCalculadora.totalAdelantos(List.of(adelanto))));
    }
    @Test void sumasVaciasDevuelvenCero() {
        assertEquals(new BigDecimal("0.00"),PagoCalculadora.totalProduccion(List.of()));
        assertEquals(new BigDecimal("0.00"),PagoCalculadora.totalAdelantos(List.of()));
    }
}
