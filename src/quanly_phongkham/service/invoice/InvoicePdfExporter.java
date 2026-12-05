package quanly_phongkham.service.invoice;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import quanly_phongkham.model.invoice.Invoice;

/** Pure Java PDF export. Fonts are embedded, including Vietnamese glyphs. */
public class InvoicePdfExporter {
    private static final Color NAVY = new Color(19, 45, 70);
    private static final Color BLUE = new Color(0, 100, 175);
    private static final Color MUTED = new Color(88, 104, 118);
    private static final Color BORDER = new Color(186, 207, 220);
    private static final Color PALE_BLUE = new Color(233, 246, 253);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final float MARGIN = 44;

    /** Never overwrites an existing file; failed writes do not leave a partial destination PDF. */
    public Path exportInvoice(Invoice invoice, Path outputFile) throws IOException {
        Path destination = outputFile.toAbsolutePath().normalize();
        if (Files.exists(destination)) throw new FileAlreadyExistsException(destination.toString());
        Path parent = destination.getParent();
        if (parent == null || !Files.isDirectory(parent)) {
            throw new IOException("Thư mục lưu PDF không tồn tại.");
        }
        Path temporary = Files.createTempFile(parent, ".invoice-", ".tmp");
        try {
            writeDocument(invoice, temporary);
            // Same-directory move: the final name is exposed only after the complete PDF has been saved.
            Files.move(temporary, destination);
            return destination;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void writeDocument(Invoice invoice, Path target) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDType0Font regular = loadFont(document, "/fonts/NotoSans-Regular.ttf");
            PDType0Font bold = loadFont(document, "/fonts/NotoSans-Bold.ttf");
            document.getDocumentInformation().setTitle("Hóa đơn " + invoice.invoiceId());
            document.getDocumentInformation().setAuthor(invoice.clinicName());
            document.getDocumentInformation().setCreator("Quản lý phòng khám");
            try (InvoiceLayout layout = new InvoiceLayout(document, regular, bold)) {
                layout.paragraph(invoice.clinicName(), 18, true, BLUE);
                if (invoice.clinicAddress() != null && !invoice.clinicAddress().isBlank()) {
                    layout.paragraph("Địa chỉ: " + invoice.clinicAddress(), 10, false, MUTED);
                }
                if (invoice.clinicPhoneNumber() != null && !invoice.clinicPhoneNumber().isBlank()) {
                    layout.paragraph("Điện thoại: " + invoice.clinicPhoneNumber(), 10, false, MUTED);
                }
                layout.gap(12);
                layout.rule();
                layout.gap(18);
                layout.centered("HÓA ĐƠN KHÁM BỆNH", 20, true, NAVY);
                layout.gap(8);
                layout.paragraph("Mã hóa đơn: " + invoice.invoiceId(), 11, true, NAVY);
                layout.paragraph("Ngày lập: " + DATE_FORMAT.format(invoice.issueDate()), 11, false, NAVY);
                layout.gap(16);
                layout.paragraph("THÔNG TIN BỆNH NHÂN", 10, true, BLUE);
                layout.gap(6);
                layout.paragraph("Mã bệnh nhân: " + invoice.patientId(), 11, false, NAVY);
                layout.paragraph("Họ và tên: " + invoice.patientName(), 11, false, NAVY);
                layout.paragraph("Số điện thoại: " + invoice.patientPhoneNumber(), 11, false, NAVY);
                layout.paragraph("Bác sĩ khám: " + invoice.doctorName() + " (" + invoice.doctorId() + ")", 11, false, NAVY);
                layout.paragraph("Ngày khám: " + DATE_FORMAT.format(invoice.visitDate()), 11, false, NAVY);
                layout.gap(18);
                layout.feeTable(invoice.amount());
                layout.gap(26);
                layout.signatures();
            }
            for (int index = 0; index < document.getNumberOfPages(); index++) {
                PDPage page = document.getPage(index);
                try (PDPageContentStream stream = new PDPageContentStream(document, page,
                        PDPageContentStream.AppendMode.APPEND, true, true)) {
                    drawText(stream, regular, 8, MUTED, MARGIN, 27,
                            "Hóa đơn " + invoice.invoiceId());
                    String pageNumber = "Trang " + (index + 1) + "/" + document.getNumberOfPages();
                    drawText(stream, regular, 8, MUTED,
                            page.getMediaBox().getWidth() - MARGIN - textWidth(regular, 8, pageNumber), 27, pageNumber);
                }
            }
            document.save(target.toFile());
        } catch (IllegalArgumentException ex) {
            throw new IOException("Có ký tự không được font PDF hỗ trợ; không xuất file thiếu nội dung.", ex);
        }
    }

    private PDType0Font loadFont(PDDocument document, String resource) throws IOException {
        try (InputStream input = InvoicePdfExporter.class.getResourceAsStream(resource)) {
            if (input == null) throw new IOException("Thiếu font xuất PDF: " + resource);
            return PDType0Font.load(document, input, true);
        }
    }

    private static String normalizeText(String text) {
        return Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFC)
                .replaceAll("[\\p{Cntrl}]", " ").trim();
    }

    private static float textWidth(PDType0Font font, float fontSize, String text) throws IOException {
        return font.getStringWidth(normalizeText(text)) / 1000f * fontSize;
    }

    private static void drawText(PDPageContentStream stream, PDType0Font font, float size,
            Color color, float x, float y, String text) throws IOException {
        stream.beginText();
        stream.setFont(font, size);
        stream.setNonStrokingColor(color);
        stream.newLineAtOffset(x, y);
        stream.showText(normalizeText(text));
        stream.endText();
    }

    private static final class InvoiceLayout implements AutoCloseable {
        private final PDDocument document;
        private final PDType0Font regular;
        private final PDType0Font bold;
        private PDPage page;
        private PDPageContentStream stream;
        private float y;

        InvoiceLayout(PDDocument document, PDType0Font regular, PDType0Font bold) throws IOException {
            this.document = document;
            this.regular = regular;
            this.bold = bold;
            newPage();
        }

        private float width() { return page.getMediaBox().getWidth() - 2 * MARGIN; }

        private void newPage() throws IOException {
            if (stream != null) stream.close();
            page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            stream = new PDPageContentStream(document, page);
            y = page.getMediaBox().getHeight() - MARGIN;
        }

        private void ensureSpace(float height) throws IOException {
            if (y - height < 52) newPage();
        }

        void gap(float height) throws IOException {
            ensureSpace(height);
            y -= height;
        }

        void rule() throws IOException {
            ensureSpace(2);
            stream.setStrokingColor(BORDER);
            stream.setLineWidth(0.7f);
            stream.moveTo(MARGIN, y);
            stream.lineTo(MARGIN + width(), y);
            stream.stroke();
        }

        void paragraph(String value, float size, boolean strong, Color color) throws IOException {
            PDType0Font font = strong ? bold : regular;
            for (String line : wrap(value, font, size)) {
                ensureSpace(size * 1.45f);
                y -= size;
                drawText(stream, font, size, color, MARGIN, y, line);
                y -= size * 0.45f;
            }
        }

        void centered(String value, float size, boolean strong, Color color) throws IOException {
            PDType0Font font = strong ? bold : regular;
            for (String line : wrap(value, font, size)) {
                ensureSpace(size * 1.45f);
                y -= size;
                drawText(stream, font, size, color, MARGIN + (width() - textWidth(font, size, line)) / 2, y, line);
                y -= size * 0.45f;
            }
        }

        private List<String> wrap(String value, PDType0Font font, float size) throws IOException {
            String text = normalizeText(value);
            if (text.isEmpty()) return List.of();
            List<String> lines = new ArrayList<>();
            String line = "";
            for (String word : text.split("\\s+")) {
                String candidate = line.isEmpty() ? word : line + " " + word;
                if (textWidth(font, size, candidate) <= width()) {
                    line = candidate;
                    continue;
                }
                if (!line.isEmpty()) { lines.add(line); line = ""; }
                // Break long tokens as well as normal words, so full names/addresses never clip.
                for (int offset = 0; offset < word.length();) {
                    int codePoint = word.codePointAt(offset);
                    String character = new String(Character.toChars(codePoint));
                    if (!line.isEmpty() && textWidth(font, size, line + character) > width()) {
                        lines.add(line);
                        line = "";
                    }
                    line += character;
                    offset += Character.charCount(codePoint);
                }
            }
            if (!line.isEmpty()) lines.add(line);
            return lines;
        }

        void feeTable(long amount) throws IOException {
            // Keep the fee table and signature area together, even with long clinic/patient text.
            ensureSpace(246);
            float top = y;
            stream.setNonStrokingColor(PALE_BLUE);
            stream.addRect(MARGIN, top - 32, width(), 32);
            stream.fill();
            stream.setStrokingColor(BORDER);
            stream.addRect(MARGIN, top - 120, width(), 120);
            stream.stroke();
            drawText(stream, bold, 10, NAVY, MARGIN + 12, top - 21, "Nội dung");
            String heading = "Thành tiền (VND)";
            drawText(stream, bold, 10, NAVY, MARGIN + width() - 12 - textWidth(bold, 10, heading), top - 21, heading);
            drawText(stream, regular, 11, NAVY, MARGIN + 12, top - 59, "Phí khám bệnh");
            String money = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(amount) + " đ";
            float size = 12;
            while (size > 8 && textWidth(regular, size, money) > width() * 0.56f) size -= 0.5f;
            drawText(stream, regular, size, NAVY, MARGIN + width() - 12 - textWidth(regular, size, money), top - 59, money);
            stream.setNonStrokingColor(PALE_BLUE);
            stream.addRect(MARGIN, top - 120, width(), 43);
            stream.fill();
            drawText(stream, bold, 11, NAVY, MARGIN + 12, top - 104, "TỔNG CỘNG");
            size = 14;
            while (size > 8 && textWidth(bold, size, money) > width() * 0.56f) size -= 0.5f;
            drawText(stream, bold, size, BLUE, MARGIN + width() - 12 - textWidth(bold, size, money), top - 104, money);
            y = top - 120;
        }

        void signatures() throws IOException {
            ensureSpace(100);
            float leftCenter = MARGIN + width() * 0.25f;
            float rightCenter = MARGIN + width() * 0.75f;
            drawText(stream, bold, 10, NAVY, leftCenter - textWidth(bold, 10, "Người lập hóa đơn") / 2,
                    y - 10, "Người lập hóa đơn");
            drawText(stream, bold, 10, NAVY, rightCenter - textWidth(bold, 10, "Người thanh toán") / 2,
                    y - 10, "Người thanh toán");
            String note = "(Ký, ghi rõ họ tên)";
            drawText(stream, regular, 9, MUTED, leftCenter - textWidth(regular, 9, note) / 2, y - 26, note);
            drawText(stream, regular, 9, MUTED, rightCenter - textWidth(regular, 9, note) / 2, y - 26, note);
            y -= 100;
        }

        @Override public void close() throws IOException {
            if (stream != null) stream.close();
        }
    }
}
