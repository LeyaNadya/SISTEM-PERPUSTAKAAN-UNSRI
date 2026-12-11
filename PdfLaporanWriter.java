package service;

import config.Format;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Generator berkas PDF (PDF 1.4, A4 Landscape) murni Java tanpa pustaka eksternal
 * untuk memenuhi kebutuhan F12: Cetak Laporan PDF.
 */
public final class PdfLaporanWriter {
    private static final float PAGE_W = 842f;
    private static final float PAGE_H = 595f;
    private static final float MARGIN = 40f;
    private static final float CONTENT_W = PAGE_W - 2 * MARGIN;
    private static final float ROW_H = 20f;
    private static final float HEADER_H = 24f;

    private PdfLaporanWriter() {
    }

    public static void tulis(LaporanService.HasilLaporan laporan, Path tujuan) throws IOException {
        List<List<Object[]>> halaman = pecahHalaman(laporan.baris, 19);
        if (halaman.isEmpty()) {
            halaman.add(List.of());
        }

        List<String> streamHalaman = new ArrayList<>();
        int totalHal = halaman.size();
        for (int i = 0; i < totalHal; i++) {
            streamHalaman.add(susunKontenHalaman(laporan, halaman.get(i), i + 1, totalHal));
        }

        byte[] pdfBytes = rakitPdf(streamHalaman);
        Files.write(tujuan, pdfBytes);
    }

    private static List<List<Object[]>> pecahHalaman(List<Object[]> baris, int perHalaman) {
        List<List<Object[]>> hasil = new ArrayList<>();
        for (int i = 0; i < baris.size(); i += perHalaman) {
            hasil.add(baris.subList(i, Math.min(i + perHalaman, baris.size())));
        }
        return hasil;
    }

    private static String susunKontenHalaman(LaporanService.HasilLaporan lap, List<Object[]> rows,
                                             int hal, int totalHal) {
        StringBuilder sb = new StringBuilder();
        float y = PAGE_H - MARGIN;

        // Kop Laporan
        sb.append("0.11 0.24 0.44 rg\n");
        sb.append(String.format("BT /F2 14 Tf %.1f %.1f Td (%s) Tj ET\n",
                MARGIN, y - 4, esc("UPT PERPUSTAKAAN UNIVERSITAS SRIWIJAYA KAMPUS PALEMBANG")));
        y -= 20;
        sb.append("0.20 0.20 0.20 rg\n");
        sb.append(String.format("BT /F2 11 Tf %.1f %.1f Td (%s) Tj ET\n",
                MARGIN, y, esc("Laporan " + lap.jenis + " | Periode: "
                        + Format.tanggal(lap.dari) + " s.d. " + Format.tanggal(lap.sampai))));
        y -= 10;
        sb.append("0.75 0.78 0.84 RG 1 w\n");
        sb.append(String.format("%.1f %.1f m %.1f %.1f l S\n", MARGIN, y, PAGE_W - MARGIN, y));
        y -= 18;

        int colCount = Math.max(1, lap.kolom.size());
        float colW = CONTENT_W / colCount;
        int maxChars = Math.max(10, (int) (colW / 5.2f));

        // Header Tabel
        sb.append("0.11 0.24 0.44 rg\n");
        sb.append(String.format("%.1f %.1f %.1f %.1f re f\n", MARGIN, y - HEADER_H, CONTENT_W, HEADER_H));
        sb.append("1 1 1 rg\n");
        for (int c = 0; c < lap.kolom.size(); c++) {
            float x = MARGIN + c * colW + 6;
            sb.append(String.format("BT /F2 9 Tf %.1f %.1f Td (%s) Tj ET\n",
                    x, y - 16, esc(potong(lap.kolom.get(c), maxChars))));
        }
        y -= HEADER_H;

        // Baris Data
        for (int r = 0; r < rows.size(); r++) {
            if (r % 2 == 1) {
                sb.append("0.96 0.97 0.99 rg\n");
                sb.append(String.format("%.1f %.1f %.1f %.1f re f\n", MARGIN, y - ROW_H, CONTENT_W, ROW_H));
            }
            sb.append("0.88 0.90 0.94 RG 0.5 w\n");
            sb.append(String.format("%.1f %.1f m %.1f %.1f l S\n", MARGIN, y - ROW_H, PAGE_W - MARGIN, y - ROW_H));

            Object[] row = rows.get(r);
            sb.append("0.15 0.15 0.15 rg\n");
            for (int c = 0; c < Math.min(row.length, colCount); c++) {
                float x = MARGIN + c * colW + 6;
                String teks = row[c] == null ? "" : String.valueOf(row[c]);
                sb.append(String.format("BT /F1 8.5 Tf %.1f %.1f Td (%s) Tj ET\n",
                        x, y - 14, esc(potong(teks, maxChars))));
            }
            y -= ROW_H;
        }

        // Footer
        sb.append("0.45 0.45 0.45 rg\n");
        sb.append(String.format("BT /F1 8.5 Tf %.1f %.1f Td (%s) Tj ET\n",
                MARGIN, 24f, esc("Total baris: " + lap.baris.size())));
        sb.append(String.format("BT /F1 8.5 Tf %.1f %.1f Td (%s) Tj ET\n",
                PAGE_W - MARGIN - 90, 24f, esc("Halaman " + hal + " dari " + totalHal)));

        return sb.toString();
    }

    private static String potong(String s, int max) {
        if (s.length() <= max) {
            return s;
        }
        return max > 3 ? s.substring(0, max - 3) + "..." : s.substring(0, max);
    }

    private static String esc(String s) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\\' || ch == '(' || ch == ')') {
                out.append('\\').append(ch);
            } else if (ch >= 32 && ch <= 126) {
                out.append(ch);
            } else if (ch >= 160 && ch <= 255) {
                out.append(ch);
            } else {
                out.append(' ');
            }
        }
        return out.toString();
    }

    private static byte[] rakitPdf(List<String> streams) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        out.write("%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));

        // 1: Catalog, 2: Pages, 3: F1 Helvetica, 4: F2 Helvetica-Bold
        int firstPageObj = 5;
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < streams.size(); i++) {
            kids.append(firstPageObj + i * 2).append(" 0 R ");
        }

        tambahObjek(out, offsets, 1, "<< /Type /Catalog /Pages 2 0 R >>");
        tambahObjek(out, offsets, 2, "<< /Type /Pages /Kids [ " + kids + "] /Count " + streams.size() + " >>");
        tambahObjek(out, offsets, 3, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");
        tambahObjek(out, offsets, 4, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>");

        for (int i = 0; i < streams.size(); i++) {
            int pageObj = firstPageObj + i * 2;
            int contentObj = pageObj + 1;
            byte[] streamBytes = streams.get(i).getBytes(StandardCharsets.ISO_8859_1);
            tambahObjek(out, offsets, pageObj,
                    "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] "
                            + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> "
                            + "/Contents " + contentObj + " 0 R >>");
            String header = "<< /Length " + streamBytes.length + " >>\nstream\n";
            String footer = "\nendstream";
            offsets.add(out.size());
            out.write((contentObj + " 0 obj\n" + header).getBytes(StandardCharsets.ISO_8859_1));
            out.write(streamBytes);
            out.write((footer + "\nendobj\n").getBytes(StandardCharsets.ISO_8859_1));
        }

        int xrefPos = out.size();
        int totalObjs = offsets.size() + 1;
        out.write(("xref\n0 " + totalObjs + "\n").getBytes(StandardCharsets.ISO_8859_1));
        out.write("0000000000 65535 f \n".getBytes(StandardCharsets.ISO_8859_1));
        for (int off : offsets) {
            out.write(String.format("%010d 00000 n \n", off).getBytes(StandardCharsets.ISO_8859_1));
        }
        out.write(("trailer\n<< /Size " + totalObjs + " /Root 1 0 R >>\nstartxref\n" + xrefPos + "\n%%EOF\n")
                .getBytes(StandardCharsets.ISO_8859_1));
        return out.toByteArray();
    }

    private static void tambahObjek(ByteArrayOutputStream out, List<Integer> offsets, int id, String body)
            throws IOException {
        offsets.add(out.size());
        out.write((id + " 0 obj\n" + body + "\nendobj\n").getBytes(StandardCharsets.ISO_8859_1));
    }
}
