package pe.utp.puntadaexacta.api.dto;
import pe.utp.puntadaexacta.domain.entity.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
public final class Responses {
    private Responses() { }
    public record Catalogo(Long id,String nombre) { }
    public record TrabajadorDto(Long id,Long tallerId,Long cargoId,String cargo,
                                String nombres,String apellidos,String dni,String telefono,LocalDate fechaIngreso,boolean activo) {
        public static TrabajadorDto of(Trabajador t) { return new TrabajadorDto(t.getId(),t.getTaller().getId(),
            t.getCargo().getId(),t.getCargo().getNombreCargo(),t.getNombres(),t.getApellidos(),
            t.getDni(),t.getTelefono(),t.getFechaIngreso(),t.isActivo()); }
    }
    public record TarifaDto(Long id,Long prendaId,String prenda,Long operacionId,String operacion,
                            BigDecimal precioUnitario,boolean activo) {
        public static TarifaDto of(Tarifa t) { return new TarifaDto(t.getId(),t.getPrenda().getId(),
            t.getPrenda().getNombrePrenda(),t.getOperacion().getId(),t.getOperacion().getNombreOperacion(),
            t.getPrecioUnitario(),t.isActivo()); }
    }
    public record ProduccionDto(Long id,Long trabajadorId,String trabajador,String prendaOperacion,
                                LocalDate fecha,int cantidad,BigDecimal precioAplicado,BigDecimal importe,String estado) {
        public static ProduccionDto of(Produccion p) { return new ProduccionDto(p.getId(),p.getTrabajador().getId(),
            p.getTrabajador().nombreCompleto(),p.getTarifa().descripcion(),p.getFechaProduccion(),p.getCantidad(),
            p.getPrecioAplicado(),p.calcularImporte(),p.getPago()==null?"PENDIENTE":"PAGADA"); }
    }
    public record AdelantoDto(Long id,Long trabajadorId,String trabajador,LocalDate fecha,BigDecimal monto,
                              String motivo,String estado) {
        public static AdelantoDto of(Adelanto a) { return new AdelantoDto(a.getId(),a.getTrabajador().getId(),
            a.getTrabajador().nombreCompleto(),a.getFechaAdelanto(),a.getMonto(),a.getMotivo(),
            a.getPago()==null?"PENDIENTE":"DESCONTADO"); }
    }
    public record DesglosePago(Long trabajadorId,String trabajador,LocalDate desde,LocalDate hasta,
                               List<ProduccionDto> producciones,List<AdelantoDto> adelantos,
                               BigDecimal montoGanado,BigDecimal totalAdelantos,BigDecimal pagoFinal) { }
    public record PagoDto(Long id,LocalDateTime fechaPago,String rutaBoleta,DesglosePago detalle) { }
    public record Dashboard(long trabajadoresActivos,BigDecimal produccionPendienteSemana,
                            BigDecimal adelantosPendientes,LocalDate siguienteCierre,
                            List<ProduccionDto> ultimosRegistros) { }
}
