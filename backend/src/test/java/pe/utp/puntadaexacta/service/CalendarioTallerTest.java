package pe.utp.puntadaexacta.service;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.assertEquals;
class CalendarioTallerTest {
    @Test void semanaDeLunesASabado(){
        LocalDate jueves=LocalDate.of(2026,10,29);
        assertEquals(LocalDate.of(2026,10,26),CalendarioTaller.lunes(jueves));
        assertEquals(LocalDate.of(2026,10,31),CalendarioTaller.sabado(jueves));
    }
}
