package co.sena.cimm.adso.donacionSpring.util;

import co.sena.cimm.adso.donacionSpring.dto.response.DonacionResponse;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.PdfContentByte;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class PdfGeneratorUtil {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ═══════════════════════════════════════════════════════════════
    // PALETA DE COLORES - BloodBank (igual que tu dashboard)
    // ═══════════════════════════════════════════════════════════════

    // Fondos
    private static final Color COLOR_FONDO_PAGINA = new Color(252, 245, 245); // Crema/rosa muy pálido
    private static final Color COLOR_FONDO_TARJETA = new Color(255, 255, 255); // Blanco puro
    private static final Color COLOR_FONDO_ALT = new Color(250, 242, 242); // Rosa alternado suave

    // Acentos principales (de tus tarjetas)
    private static final Color COLOR_DONANTES = new Color(198, 134, 134); // Terracota/rosa viejo
    private static final Color COLOR_DONACIONES = new Color(106, 176, 154); // Verde menta
    private static final Color COLOR_UNIDADES = new Color(212, 163, 116); // Naranja cálido
    private static final Color COLOR_STOCK_BAJO = new Color(120, 160, 190); // Azul acero

    // Textos
    private static final Color COLOR_TEXTO_PRINCIPAL = new Color(60, 60, 60); // Gris oscuro
    private static final Color COLOR_TEXTO_SECUNDARIO = new Color(130, 130, 130); // Gris medio
    private static final Color COLOR_TEXTO_CLARO = new Color(255, 255, 255); // Blanco

    // Bordes y detalles
    private static final Color COLOR_BORDE_SUAVE = new Color(230, 220, 220); // Borde rosa grisáceo
    private static final Color COLOR_BORDE_ACENTO = new Color(198, 134, 134); // Borde terracota
    private static final Color COLOR_DIVIDER = new Color(232, 200, 200); // Línea separadora rosa

    public byte[] generarHistorialDonacionesPdf(List<DonacionResponse> donaciones) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            
            // Documento con fondo crema
            Document document = new Document(PageSize.A4, 35, 35, 55, 35);
            PdfWriter writer = PdfWriter.getInstance(document, baos);
            document.open();

            // ── FONDO DE PÁGINA (crema/rosa pálido) ───────────────
            PdfContentByte canvas = writer.getDirectContentUnder();
            canvas.setColorFill(COLOR_FONDO_PAGINA);
            canvas.rectangle(0, 0, document.getPageSize().getWidth(), document.getPageSize().getHeight());
            canvas.fill();

            // ── BARRA SUPERIOR DECORATIVA (terracota) ──────────────
            PdfContentByte canvasTop = writer.getDirectContent();
            canvasTop.setColorFill(COLOR_DONANTES);
            canvasTop.roundRectangle(30, document.getPageSize().getHeight() - 50, 
                                    document.getPageSize().getWidth() - 60, 22, 11);
            canvasTop.fill();

            // ── TÍTULO PRINCIPAL ───────────────────────────────────
            Font fuenteTitulo = new Font(Font.HELVETICA, 26, Font.BOLD, COLOR_TEXTO_PRINCIPAL);
            Paragraph titulo = new Paragraph("Historial de Donaciones", fuenteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingBefore(20);
            titulo.setSpacingAfter(4);
            document.add(titulo);

            // ── SUBTÍTULO CON COLOR MENTA ─────────────────────────
            Font fuenteSub = new Font(Font.HELVETICA, 11, Font.ITALIC, COLOR_DONACIONES);
            Paragraph subtitulo = new Paragraph("Registro completo de donaciones de sangre", fuenteSub);
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            subtitulo.setSpacingAfter(10);
            document.add(subtitulo);

            // ── LÍNEA SEPARADORA ROSA ─────────────────────────────
            PdfPTable separador = new PdfPTable(1);
            separador.setWidthPercentage(50);
            PdfPCell celdaSep = new PdfPCell();
            celdaSep.setBorder(Rectangle.BOTTOM);
            celdaSep.setBorderColor(COLOR_DIVIDER);
            celdaSep.setBorderWidth(2.5f);
            celdaSep.setPaddingBottom(18);
            separador.addCell(celdaSep);
            document.add(separador);

            // ── INFO DEL REPORTE ──────────────────────────────────
            Font fuenteInfo = new Font(Font.HELVETICA, 9, Font.NORMAL, COLOR_TEXTO_SECUNDARIO);
            Paragraph info = new Paragraph(
                "Generado el " + java.time.LocalDateTime.now().format(FORMATO_FECHA), fuenteInfo);
            info.setAlignment(Element.ALIGN_CENTER);
            info.setSpacingAfter(25);
            document.add(info);

            // ── TABLA CON ESTILO DE TARJETA ───────────────────────
            PdfPTable tabla = new PdfPTable(5);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{2f, 3.5f, 2f, 2.5f, 3f});
            tabla.setSpacingBefore(5);
            tabla.setSpacingAfter(20);

            // Encabezados con fondo terracota (como tarjeta de donantes)
            String[] headers = {"CÓDIGO", "DONANTE", "CANTIDAD", "FECHA", "OBSERVACIONES"};
            Font fuenteHeader = new Font(Font.HELVETICA, 10, Font.BOLD, COLOR_TEXTO_CLARO);

            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, fuenteHeader));
                cell.setBackgroundColor(COLOR_DONANTES);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setPaddingTop(14);
                cell.setPaddingBottom(14);
                cell.setPaddingLeft(8);
                cell.setPaddingRight(8);
                cell.setBorderColor(COLOR_BORDE_SUAVE);
                cell.setBorderWidth(0.5f);
                cell.setCellEvent(new RoundTopCellEvent(8));
                tabla.addCell(cell);
            }

            // Filas con colores alternados (blanco / rosa pálido)
            Font fuenteNormal = new Font(Font.HELVETICA, 9, Font.NORMAL, COLOR_TEXTO_PRINCIPAL);
            Font fuenteCodigo = new Font(Font.HELVETICA, 9, Font.BOLD, COLOR_DONANTES);
            Font fuenteCantidad = new Font(Font.HELVETICA, 9, Font.BOLD, COLOR_DONACIONES);

            for (int i = 0; i < donaciones.size(); i++) {
                DonacionResponse d = donaciones.get(i);
                Color fondoFila = (i % 2 == 0) ? COLOR_FONDO_TARJETA : COLOR_FONDO_ALT;

                // Código (negrita terracota)
                agregarCelda(tabla, d.getCodigoDonacion(), fuenteCodigo, fondoFila, Element.ALIGN_CENTER);

                // Nombre
                agregarCelda(tabla, d.getNombreDonante(), fuenteNormal, fondoFila, Element.ALIGN_LEFT);

                // Cantidad (negrita verde menta)
                agregarCelda(tabla, d.getCantidadMl() + " ml", fuenteCantidad, fondoFila, Element.ALIGN_CENTER);

                // Fecha
                String fecha = d.getFechaDonacion() != null ? 
                    d.getFechaDonacion().format(FORMATO_FECHA) : "N/A";
                agregarCelda(tabla, fecha, fuenteNormal, fondoFila, Element.ALIGN_CENTER);

                // Observaciones
                String obs = d.getObservaciones() != null && !d.getObservaciones().trim().isEmpty() 
                    ? d.getObservaciones() : "—";
                agregarCelda(tabla, obs, fuenteNormal, fondoFila, Element.ALIGN_LEFT);
            }

            // Bordes inferiores redondeados en la última fila
            if (!donaciones.isEmpty()) {
                for (int col = 0; col < 5; col++) {
                    PdfPCell lastCell = tabla.getRow(tabla.getRows().size() - 1).getCells()[col];
                    if (lastCell != null) {
                        lastCell.setCellEvent(new RoundBottomCellEvent(8));
                    }
                }
            }

            document.add(tabla);

            // ── RESUMEN EN TARJETA CON BORDES REDONDEADOS ─────────
            int totalMl = donaciones.stream().mapToInt(DonacionResponse::getCantidadMl).sum();
            int promedio = totalMl / donaciones.size();

            PdfPTable tarjetaResumen = new PdfPTable(3);
            tarjetaResumen.setWidthPercentage(100);
            tarjetaResumen.setWidths(new float[]{1f, 1f, 1f});
            tarjetaResumen.setSpacingBefore(10);

            // Tarjeta 1: Total donaciones (terracota)
            agregarMiniTarjeta(tarjetaResumen, String.valueOf(donaciones.size()), 
                "Donaciones", COLOR_DONANTES, "📋");

            // Tarjeta 2: Volumen total (verde menta)
            agregarMiniTarjeta(tarjetaResumen, totalMl + " ml", 
                "Volumen total", COLOR_DONACIONES, "💧");

            // Tarjeta 3: Promedio (naranja cálido)
            agregarMiniTarjeta(tarjetaResumen, promedio + " ml", 
                "Promedio", COLOR_UNIDADES, "📊");

            document.add(tarjetaResumen);

            // ── PIE DE PÁGINA ─────────────────────────────────────
            Font fuenteFooter = new Font(Font.HELVETICA, 8, Font.ITALIC, COLOR_TEXTO_SECUNDARIO);
            Paragraph footer = new Paragraph("BloodBank — SENA CIMM · ADSO", fuenteFooter);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(30);
            document.add(footer);

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error al generar el PDF del historial de donaciones", e);
        }
    }

    // ── MÉTODOS AUXILIARES ─────────────────────────────────────

    private void agregarCelda(PdfPTable tabla, String texto, Font fuente, Color fondo, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, fuente));
        cell.setBackgroundColor(fondo);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPaddingTop(11);
        cell.setPaddingBottom(11);
        cell.setPaddingLeft(10);
        cell.setPaddingRight(10);
        cell.setBorderColor(COLOR_BORDE_SUAVE);
        cell.setBorderWidth(0.5f);
        cell.setUseAscender(true);
        tabla.addCell(cell);
    }

    private void agregarMiniTarjeta(PdfPTable tabla, String valor, String etiqueta,
            Color color, String icono) {
        Font fuenteValor = new Font(Font.HELVETICA, 18, Font.BOLD, color);
        Font fuenteEtiqueta = new Font(Font.HELVETICA, 9, Font.NORMAL, COLOR_TEXTO_SECUNDARIO);

        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(COLOR_FONDO_TARJETA);
        cell.setBorderColor(COLOR_BORDE_SUAVE);
        cell.setBorderWidth(1);
        cell.setPadding(15);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setCellEvent(new RoundRectangleCellEvent(color, 12));

        Paragraph pValor = new Paragraph(icono + " " + valor, fuenteValor);
        pValor.setAlignment(Element.ALIGN_CENTER);
        pValor.setSpacingAfter(4);

        Paragraph pEtiqueta = new Paragraph(etiqueta, fuenteEtiqueta);
        pEtiqueta.setAlignment(Element.ALIGN_CENTER);

        cell.addElement(pValor);
        cell.addElement(pEtiqueta);
        tabla.addCell(cell);
    }

    // ── EVENTOS PARA BORDES REDONDEADOS ────────────────────────

    private static class RoundTopCellEvent implements com.lowagie.text.pdf.PdfPCellEvent {
        private final int radius;

        public RoundTopCellEvent(int radius) {
            this.radius = radius;
        }

        @Override
        public void cellLayout(PdfPCell cell, Rectangle pos, PdfContentByte[] canvases) {
            PdfContentByte cb = canvases[com.lowagie.text.pdf.PdfPTable.LINECANVAS];
            cb.setColorStroke(cell.getBorderColor());
            cb.setLineWidth(0.5f);
            float x = pos.getLeft(), y = pos.getBottom(), w = pos.getWidth(), h = pos.getHeight();
            cb.moveTo(x, y);
            cb.lineTo(x, y + h - radius);
            cb.curveTo(x, y + h, x + radius, y + h);
            cb.lineTo(x + w - radius, y + h);
            cb.curveTo(x + w, y + h, x + w, y + h - radius);
            cb.lineTo(x + w, y);
            cb.lineTo(x, y);
            cb.stroke();
        }
    }

    private static class RoundBottomCellEvent implements com.lowagie.text.pdf.PdfPCellEvent {
        private final int radius;

        public RoundBottomCellEvent(int radius) {
            this.radius = radius;
        }

        @Override
        public void cellLayout(PdfPCell cell, Rectangle pos, PdfContentByte[] canvases) {
            PdfContentByte cb = canvases[com.lowagie.text.pdf.PdfPTable.LINECANVAS];
            cb.setColorStroke(cell.getBorderColor());
            cb.setLineWidth(0.5f);
            float x = pos.getLeft(), y = pos.getBottom(), w = pos.getWidth(), h = pos.getHeight();
            cb.moveTo(x, y + h);
            cb.lineTo(x, y + radius);
            cb.curveTo(x, y, x + radius, y);
            cb.lineTo(x + w - radius, y);
            cb.curveTo(x + w, y, x + w, y + radius);
            cb.lineTo(x + w, y + h);
            cb.lineTo(x, y + h);
            cb.stroke();
        }
    }

    private static class RoundRectangleCellEvent implements com.lowagie.text.pdf.PdfPCellEvent {
        private final Color borderColor;
        private final int radius;

        public RoundRectangleCellEvent(Color borderColor, int radius) {
            this.borderColor = borderColor;
            this.radius = radius;
        }

        @Override
        public void cellLayout(PdfPCell cell, Rectangle pos, PdfContentByte[] canvases) {
            PdfContentByte cb = canvases[com.lowagie.text.pdf.PdfPTable.LINECANVAS];
            cb.setColorStroke(borderColor);
            cb.setLineWidth(2f);
            cb.setColorFill(cell.getBackgroundColor());
            float x = pos.getLeft() + 1, y = pos.getBottom() + 1;
            float w = pos.getWidth() - 2, h = pos.getHeight() - 2;
            cb.roundRectangle(x, y, w, h, radius);
            cb.fillStroke();
        }
    }
}