import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import javax.swing.JTable;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PDFExporter {

    public static void exportTable(JTable table, String filePath) throws Exception {
        if (table.getRowCount() == 0) {
            throw new Exception("Table is empty. Nothing to export.");
        }

        // Create document with A4 size and margins
        Document document = new Document(PageSize.A4, 50, 50, 70, 50);
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(filePath));

        // Add page numbers
        writer.setPageEvent(new PdfPageEventHelper() {
            public void onEndPage(PdfWriter writer, Document document) {
                Font footerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.ITALIC, BaseColor.GRAY);
                Phrase footer = new Phrase("Page " + document.getPageNumber(), footerFont);
                ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_CENTER, footer,
                        document.getPageSize().getWidth() / 2, document.bottomMargin() - 10, 0);
            }
        });

        document.open();

        // Title
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, new BaseColor(34, 49, 63));
        Paragraph title = new Paragraph("Student Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        // Subtitle
        Font subtitleFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.DARK_GRAY);
        Paragraph subtitle = new Paragraph("A comprehensive overview of student information", subtitleFont);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(10);
        document.add(subtitle);

        // Timestamp
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        Paragraph timestamp = new Paragraph("Generated on: " + date, subtitleFont);
        timestamp.setAlignment(Element.ALIGN_CENTER);
        timestamp.setSpacingAfter(20);
        document.add(timestamp);

        // Introductory paragraph
        Font bodyFont = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, BaseColor.BLACK);
        Paragraph intro = new Paragraph(
                "This report contains detailed information about students currently enrolled in the system. "
                        + "It is intended to provide administrators and teachers with insights on student progress, "
                        + "performance, and enrollment status. Use this report for analysis and record-keeping purposes.\n\n",
                bodyFont
        );
        intro.setAlignment(Element.ALIGN_JUSTIFIED);
        intro.setSpacingAfter(15);
        document.add(intro);

        // Table
        PdfPTable pdfTable = new PdfPTable(table.getColumnCount());
        pdfTable.setWidthPercentage(100);
        pdfTable.setSpacingBefore(10f);
        pdfTable.setSpacingAfter(10f);
        pdfTable.setHeaderRows(1);

        // Headers
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE);
        BaseColor headerColor = new BaseColor(52, 152, 219); // Blue header
        for (int i = 0; i < table.getColumnCount(); i++) {
            PdfPCell cell = new PdfPCell(new Phrase(table.getColumnName(i), headerFont));
            cell.setBackgroundColor(headerColor);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(8);
            pdfTable.addCell(cell);
        }

        // Data rows with alternating colors
        Font dataFont = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, BaseColor.BLACK);
        BaseColor rowColor1 = BaseColor.WHITE;
        BaseColor rowColor2 = new BaseColor(236, 240, 241); // Light gray
        for (int row = 0; row < table.getRowCount(); row++) {
            for (int col = 0; col < table.getColumnCount(); col++) {
                PdfPCell cell = new PdfPCell(new Phrase(table.getValueAt(row, col).toString(), dataFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setPadding(6);
                cell.setBackgroundColor(row % 2 == 0 ? rowColor1 : rowColor2);
                pdfTable.addCell(cell);
            }
        }

        document.add(pdfTable);

        // Closing paragraph
        Paragraph closing = new Paragraph(
                "End of the student report. The information above is accurate as of the generation date. "
                        + "Please handle this document responsibly and contact the administration for any updates or corrections.",
                bodyFont
        );
        closing.setAlignment(Element.ALIGN_JUSTIFIED);
        closing.setSpacingBefore(15);
        document.add(closing);

        document.close();
    }
}
