package com.dayafabricflow.common.util;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PdfExportService {

    private final BarcodeService barcodeService;

    public byte[] generateTableReportPdf(String title, String subtitle, List<String> headers, List<List<String>> rows) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 28, 28, 32, 28);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(15, 23, 42));
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(71, 85, 105));
            Font thFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            Font tdFont = FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(30, 41, 59));

            Paragraph brand = new Paragraph("DAYA FABRICFLOW ERP  |  Daya Apparel Export (Pvt) Ltd", subFont);
            doc.add(brand);
            Paragraph pTitle = new Paragraph(title, headerFont);
            pTitle.setSpacingBefore(4);
            doc.add(pTitle);
            if (subtitle != null && !subtitle.isBlank()) {
                Paragraph pSub = new Paragraph(subtitle, subFont);
                pSub.setSpacingAfter(10);
                doc.add(pSub);
            }

            PdfPTable table = new PdfPTable(headers.size());
            table.setWidthPercentage(100);
            table.setSpacingBefore(8);

            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, thFont));
                cell.setBackgroundColor(new Color(30, 58, 138));
                cell.setPadding(6);
                cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                table.addCell(cell);
            }

            int idx = 0;
            for (List<String> row : rows) {
                Color bg = (idx++ % 2 == 0) ? Color.WHITE : new Color(248, 250, 252);
                for (String val : row) {
                    PdfPCell cell = new PdfPCell(new Phrase(val != null ? val : "", tdFont));
                    cell.setBackgroundColor(bg);
                    cell.setPadding(5);
                    table.addCell(cell);
                }
            }

            doc.add(table);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to export PDF report", e);
        }
    }

    public byte[] generateRollBarcodeSheetPdf(String grnNumber, List<RollLabelData> labels) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 24, 24, 24, 24);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(15, 23, 42));
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(15, 23, 42));
            Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(71, 85, 105));

            doc.add(new Paragraph("DAYA FABRICFLOW ERP - Fabric Roll Barcode Labels (" + grnNumber + ")", titleFont));
            doc.add(new Paragraph(" "));

            PdfPTable grid = new PdfPTable(2);
            grid.setWidthPercentage(100);

            for (RollLabelData lbl : labels) {
                PdfPCell cell = new PdfPCell();
                cell.setPadding(10);
                cell.addElement(new Paragraph(lbl.rollCode() + "  [" + lbl.materialCode() + "]", labelFont));
                cell.addElement(new Paragraph(lbl.materialName() + " | Shade: " + lbl.shadeCode() + " | Qty: " + lbl.length(), metaFont));
                byte[] barcodePng = barcodeService.generateCode128Png(lbl.barcodeValue(), 240, 48);
                Image img = Image.getInstance(barcodePng);
                img.scaleToFit(200, 44);
                cell.addElement(img);
                cell.addElement(new Paragraph(lbl.barcodeValue(), metaFont));
                grid.addCell(cell);
            }
            if (labels.size() % 2 != 0) {
                grid.addCell(new PdfPCell(new Phrase("")));
            }

            doc.add(grid);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate barcode label PDF", e);
        }
    }

    public record RollLabelData(String rollCode, String barcodeValue, String materialCode, String materialName, String shadeCode, String length) {}
}
