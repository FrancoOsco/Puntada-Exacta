package pe.utp.puntadaexacta.api;
import pe.utp.puntadaexacta.service.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.dao.DataIntegrityViolationException;
import java.time.OffsetDateTime;
import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    public record ApiError(String fecha,int estado,String error,String mensaje,Map<String,String> campos) { }
    private ResponseEntity<ApiError> responder(HttpStatus estado,String error,String mensaje,Map<String,String> campos) {
        return ResponseEntity.status(estado).body(new ApiError(OffsetDateTime.now().toString(),estado.value(),error,mensaje,campos));
    }
    @ExceptionHandler(NoEncontradoException.class)
    public ResponseEntity<ApiError> noExiste(NoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND,"NO_ENCONTRADO",e.getMessage(),Map.of());
    }
    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ApiError> negocio(NegocioException e) {
        return responder(HttpStatus.CONFLICT,"REGLA_DE_NEGOCIO",e.getMessage(),Map.of());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validar(MethodArgumentNotValidException e) {
        Map<String,String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> campos.put(f.getField(),f.getDefaultMessage()));
        return responder(HttpStatus.BAD_REQUEST,"VALIDACION","Revise los campos ingresados",campos);
    }
    @ExceptionHandler({IllegalArgumentException.class,org.springframework.http.converter.HttpMessageNotReadableException.class})
    public ResponseEntity<ApiError> datos(Exception e) {
        return responder(HttpStatus.BAD_REQUEST,"DATOS_INVALIDOS","Datos o formato de solicitud incorrectos",Map.of());
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> integridad(DataIntegrityViolationException e) {
        return responder(HttpStatus.CONFLICT,"INTEGRIDAD","La operación contradice una restricción de la base de datos",Map.of());
    }
}
