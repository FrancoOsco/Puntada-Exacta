package pe.utp.puntadaexacta.api.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public final class Requests {
    private Requests() { }
    public record Trabajador(
        @NotNull Long tallerId, @NotNull Long cargoId,
        @NotBlank @Size(max=60) String nombres, @NotBlank @Size(max=60) String apellidos,
        @NotBlank @Pattern(regexp="[0-9]{8}",message="El DNI debe tener 8 dígitos") String dni,
        @Size(max=15) String telefono, @NotNull LocalDate fechaIngreso) { }
    public record Tarifa(@NotNull Long prendaId,@NotNull Long operacionId,
        @NotNull @DecimalMin("0.01") @Digits(integer=4,fraction=2) BigDecimal precioUnitario) { }
    public record ActualizarTarifa(@NotNull @DecimalMin("0.01") @Digits(integer=4,fraction=2) BigDecimal precioUnitario) { }
    public record Estado(@NotNull Boolean activo) { }
    public record Produccion(@NotNull Long trabajadorId,@NotNull Long tarifaId,@NotNull LocalDate fecha,
        @NotNull @Min(1) Integer cantidad) { }
    public record Adelanto(@NotNull Long trabajadorId,@NotNull LocalDate fecha,
        @NotNull @DecimalMin("0.01") @Digits(integer=6,fraction=2) BigDecimal monto,
        @Size(max=100) String motivo) { }
    public record Cierre(@NotNull Long trabajadorId, @NotNull LocalDate desde,@NotNull LocalDate hasta) { }
}
