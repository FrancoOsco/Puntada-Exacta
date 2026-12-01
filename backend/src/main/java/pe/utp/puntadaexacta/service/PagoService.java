package pe.utp.puntadaexacta.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.utp.puntadaexacta.domain.entity.*;
import pe.utp.puntadaexacta.domain.repository.*;
import pe.utp.puntadaexacta.api.dto.Requests;
import pe.utp.puntadaexacta.api.dto.Responses.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;
@Service @RequiredArgsConstructor
public class PagoService {
    private final TrabajadorRepository trabajadorRepo;
    private final PagoSemanalRepository pagoRepo;
    private final ProduccionRepository produccionRepo;
    private final AdelantoRepository adelantoRepo;
    private final PdfService pdfService;
    @Transactional(readOnly=true)
    public DesglosePago previsualizar(Long trabajadorId,LocalDate desde,LocalDate hasta) {
        validarPeriodo(desde,hasta);
        Trabajador t=trabajadorRepo.findById(trabajadorId)
            .orElseThrow(()->new NoEncontradoException("Trabajador"));
        if(pagoRepo.existeCruce(t.getId(),desde,hasta))
            throw new NegocioException("El periodo se superpone con un cierre confirmado");
        return armarDetalle(t,desde,hasta,
            produccionRepo.findByTrabajador_IdAndPagoIsNullAndFechaProduccionBetweenOrderByFechaProduccionAscIdAsc(t.getId(),desde,hasta),
            adelantoRepo.findByTrabajador_IdAndPagoIsNullAndFechaAdelantoLessThanEqualOrderByFechaAdelantoAscIdAsc(t.getId(),hasta));
    }
    @Transactional
    public PagoDto confirmar(Requests.Cierre input) {
        validarPeriodo(input.desde(),input.hasta());
        CalendarioTaller.validarFecha(input.hasta());
        // Todas las operaciones que cambian el saldo de este trabajador bloquean esta misma fila.
        Trabajador t=trabajadorRepo.bloquearPorId(input.trabajadorId())
            .orElseThrow(()->new NoEncontradoException("Trabajador"));
        if(pagoRepo.existeCruce(t.getId(),input.desde(),input.hasta()))
            throw new NegocioException("Este periodo ya está cerrado o se solapa con otro pago");
        var producciones=produccionRepo.findByTrabajador_IdAndPagoIsNullAndFechaProduccionBetweenOrderByFechaProduccionAscIdAsc(
            t.getId(),input.desde(),input.hasta());
        var adelantos=adelantoRepo.findByTrabajador_IdAndPagoIsNullAndFechaAdelantoLessThanEqualOrderByFechaAdelantoAscIdAsc(
            t.getId(),input.hasta());
        if(producciones.isEmpty()) throw new NegocioException("No hay producción pendiente para liquidar");
        DesglosePago detalle=armarDetalle(t,input.desde(),input.hasta(),producciones,adelantos);
        if(detalle.pagoFinal().signum()<0)
            throw new NegocioException("Los adelantos exceden el monto ganado; regularice antes de confirmar");
        PagoSemanal pago=new PagoSemanal();pago.setTrabajador(t);
        pago.setFechaInicio(input.desde());pago.setFechaFin(input.hasta());
        pago.setFechaPago(LocalDateTime.now(ZoneId.of("America/Lima")));
        pagoRepo.saveAndFlush(pago);
        for(Produccion p:producciones) p.setPago(pago);
        for(Adelanto a:adelantos) a.setPago(pago);
        produccionRepo.saveAll(producciones);
        adelantoRepo.saveAll(adelantos);
        // Si falla la creación del PDF, la transacción SQL no se confirma.
        String ruta=pdfService.guardar(pago,detalle);
        pago.setRutaBoleta(ruta);
        // El resultado ya refleja registros PAGADA y adelantos DESCONTADO.
        DesglosePago confirmado=armarDetalle(t,input.desde(),input.hasta(),producciones,adelantos);
        return new PagoDto(pago.getId(),pago.getFechaPago(),ruta,confirmado);
    }
    @Transactional(readOnly=true)
    public PagoDto obtener(Long id) {
        PagoSemanal pago=pagoRepo.findById(id).orElseThrow(()->new NoEncontradoException("Pago semanal"));
        return detalleConfirmado(pago);
    }
    @Transactional(readOnly=true)
    public List<PagoDto> listar(Long trabajadorId) {
        List<PagoSemanal> pagos=trabajadorId==null?pagoRepo.findAll():pagoRepo.findByTrabajador_IdOrderByFechaInicioDesc(trabajadorId);
        return pagos.stream().map(this::detalleConfirmado).toList();
    }
    @Transactional(readOnly=true)
    public byte[] descargarBoleta(Long id) {
        PagoSemanal pago=pagoRepo.findById(id).orElseThrow(()->new NoEncontradoException("Pago semanal"));
        return pdfService.leer(pago);
    }
    @Transactional
    public PagoDto regenerarBoleta(Long id) {
        PagoSemanal pago=pagoRepo.findById(id).orElseThrow(()->new NoEncontradoException("Pago semanal"));
        PagoDto detalle=detalleConfirmado(pago);
        pago.setRutaBoleta(pdfService.guardar(pago,detalle.detalle()));
        return new PagoDto(pago.getId(),pago.getFechaPago(),pago.getRutaBoleta(),detalle.detalle());
    }
    private PagoDto detalleConfirmado(PagoSemanal pago) {
        var prod=produccionRepo.findByTrabajador_IdAndPago_IdOrderByFechaProduccionAscIdAsc(pago.getTrabajador().getId(),pago.getId());
        var adel=adelantoRepo.findByTrabajador_IdAndPago_IdOrderByFechaAdelantoAscIdAsc(pago.getTrabajador().getId(),pago.getId());
        DesglosePago d=armarDetalle(pago.getTrabajador(),pago.getFechaInicio(),pago.getFechaFin(),prod,adel);
        return new PagoDto(pago.getId(),pago.getFechaPago(),pago.getRutaBoleta(),d);
    }
    private DesglosePago armarDetalle(Trabajador t,LocalDate desde,LocalDate hasta,
                                     List<Produccion> producciones,List<Adelanto> adelantos) {
        var ganado=PagoCalculadora.totalProduccion(producciones);
        var adelantado=PagoCalculadora.totalAdelantos(adelantos);
        return new DesglosePago(t.getId(),t.nombreCompleto(),desde,hasta,
            producciones.stream().map(ProduccionDto::of).toList(),
            adelantos.stream().map(AdelantoDto::of).toList(),
            ganado,adelantado,PagoCalculadora.neto(ganado,adelantado));
    }
    private void validarPeriodo(LocalDate desde,LocalDate hasta) {
        if(desde==null||hasta==null) throw new IllegalArgumentException("Fechas requeridas");
        if(hasta.isBefore(desde)) throw new NegocioException("La fecha fin no puede ser anterior a inicio");
        if(ChronoUnit.DAYS.between(desde,hasta)>6)
            throw new NegocioException("El cierre debe abarcar un máximo de 7 días");
    }
}
