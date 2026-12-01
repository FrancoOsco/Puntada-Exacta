package pe.utp.puntadaexacta.service;
import java.time.*;
import java.time.temporal.*;
public final class CalendarioTaller {
    private CalendarioTaller() { }
    public static LocalDate hoy() { return LocalDate.now(ZoneId.of("America/Lima")); }
    public static LocalDate lunes(LocalDate dia) { return dia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)); }
    public static LocalDate sabado(LocalDate dia) { return lunes(dia).plusDays(5); }
    public static void validarFecha(LocalDate fecha) {
        if(fecha.isAfter(hoy())) throw new NegocioException("No se permiten fechas futuras");
    }
}
