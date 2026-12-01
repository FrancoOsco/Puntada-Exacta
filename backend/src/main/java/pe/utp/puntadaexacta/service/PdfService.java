package pe.utp.puntadaexacta.service;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.utp.puntadaexacta.api.dto.Responses.*;
import pe.utp.puntadaexacta.domain.entity.PagoSemanal;
import pe.utp.puntadaexacta.domain.entity.Trabajador;
import pe.utp.puntadaexacta.domain.entity.Taller;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
@Service
public class PdfService {
    private static final DateTimeFormatter FECHA=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final Path raiz;
    public PdfService(@Value("${app.pdf-storage:./storage/boletas}") String storage) {
        this.raiz=Path.of(storage).toAbsolutePath().normalize();
    }
    public String guardar(PagoSemanal pago,DesglosePago detalle) {
        Trabajador trabajador=pago.getTrabajador();
        String ruta=String.format("%d/B%06d_%s.pdf",pago.getFechaFin().getYear(),pago.getId(),trabajador.getDni());
        Path archivo=resolver(ruta);
        try {
            Files.createDirectories(archivo.getParent());
            byte[] contenido=generarContenido(pago,detalle);
            // Escribir un archivo temporal reduce el riesgo de dejar un PDF incompleto.
            Path temporal=Files.createTempFile(archivo.getParent(),"boleta_",".tmp");
            try {
                Files.write(temporal,contenido);
                try { Files.move(temporal,archivo,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); }
                catch(AtomicMoveNotSupportedException e) { Files.move(temporal,archivo,StandardCopyOption.REPLACE_EXISTING); }
            } finally { Files.deleteIfExists(temporal); }
            return ruta;
        } catch(IOException | DocumentException e) {
            throw new IllegalStateException("No fue posible generar la boleta PDF: " + e.getMessage(),e);
        }
    }
    public byte[] leer(PagoSemanal pago) {
        if(pago.getRutaBoleta()==null) throw new NoEncontradoException("Boleta PDF");
        try { return Files.readAllBytes(resolver(pago.getRutaBoleta())); }
        catch(IOException e) { throw new IllegalStateException("No se pudo leer la boleta PDF; use la ruta de regeneración",e); }
    }
    private Path resolver(String ruta) {
        Path destino=raiz.resolve(ruta).normalize();
        if(!destino.startsWith(raiz)) throw new IllegalArgumentException("Ruta de boleta no permitida");
        return destino;
    }
    private String sol(BigDecimal valor) { return "S/ " + valor.toPlainString(); }
    private byte[] generarContenido(PagoSemanal pago,DesglosePago detalle) throws DocumentException {
        ByteArrayOutputStream salida=new ByteArrayOutputStream();
        Document doc=new Document(PageSize.A5,28,28,28,28);
        PdfWriter.getInstance(doc,salida);
        doc.open();
        Font titulo=new Font(Font.HELVETICA,12,Font.BOLD);
        Font subtitulo=new Font(Font.HELVETICA,9,Font.BOLD);
        Font normal=new Font(Font.HELVETICA,8);
        Taller taller=pago.getTrabajador().getTaller();
        doc.add(new Paragraph(taller.getRazonSocial().toUpperCase(),titulo));
        doc.add(new Paragraph("RUC: " + taller.getRuc() + "  " + taller.getDireccion(),normal));
        doc.add(new Paragraph(String.format("BOLETA DE PAGO N.° %06d",pago.getId()),titulo));
        doc.add(new Paragraph("Trabajador: " + detalle.trabajador(),normal));
        doc.add(new Paragraph("DNI: " + pago.getTrabajador().getDni(),normal));
        doc.add(new Paragraph("Periodo: " + detalle.desde().format(FECHA) + " al " + detalle.hasta().format(FECHA),normal));
        doc.add(new Paragraph("Producción del período",subtitulo));
        PdfPTable tabla=new PdfPTable(new float[]{2f,5f,1.6f,2.4f});
        tabla.setWidthPercentage(100);
        for(String h : new String[]{"Fecha","Prenda / Operación","Cant.","Importe"}) tabla.addCell(h);
        for(ProduccionDto p:detalle.producciones()) {
            tabla.addCell(p.fecha().format(FECHA)); tabla.addCell(p.prendaOperacion());
            tabla.addCell(String.valueOf(p.cantidad()));tabla.addCell(sol(p.importe()));
        }
        doc.add(tabla);
        doc.add(new Paragraph("Adelantos descontados",subtitulo));
        if(detalle.adelantos().isEmpty()) doc.add(new Paragraph("Sin adelantos",normal));
        for(AdelantoDto a:detalle.adelantos())
            doc.add(new Paragraph(a.fecha().format(FECHA) + " - " +
                (a.motivo()==null?"Adelanto":a.motivo()) + ": " + sol(a.monto()),normal));
        doc.add(new Paragraph("Monto ganado: " + sol(detalle.montoGanado()),normal));
        doc.add(new Paragraph("Adelantos: " + sol(detalle.totalAdelantos()),normal));
        doc.add(new Paragraph("PAGO FINAL: " + sol(detalle.pagoFinal()),titulo));
        doc.add(new Paragraph("\n\n__________________     __________________",normal));
        doc.add(new Paragraph("Firma del empleador               Firma del trabajador",normal));
        doc.add(new Paragraph("Comprobante interno; no constituye comprobante tributario SUNAT.",normal));
        doc.close();
        return salida.toByteArray();
    }
}
