package com.saborgourmet.utilidades;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Generador de archivos PDF nativo sin dependencias externas.
 * Diseñado para exportar boletas y facturas en formato de texto Courier.
 * Hecho por Sergio Soto Torres.
 */
public class MiniPDFCreator {

    public static void crearPDF(String destPath, String texto) throws IOException {
        String[] lines = texto.split("\n");
        int linesPerPage = 55;
        int totalLines = lines.length;
        int numPages = (int) Math.ceil((double) totalLines / linesPerPage);
        if (numPages == 0) {
            numPages = 1;
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        List<Long> offsets = new ArrayList<>();
        
        // El PDF contiene:
        // Objeto 1: Catalog
        // Objeto 2: Pages parent
        // Objeto 3: Font
        // Para cada página i (0 a numPages-1):
        //   Objeto (4 + 2*i): Page object
        //   Objeto (4 + 2*i + 1): Content stream
        
        // 1. PDF Header
        bos.write("%PDF-1.4\n".getBytes("ISO-8859-1"));

        // Objeto 1: Catalog
        offsets.add((long) bos.size());
        bos.write("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n".getBytes("ISO-8859-1"));

        // Objeto 2: Pages Parent
        offsets.add((long) bos.size());
        StringBuilder pagesKids = new StringBuilder();
        pagesKids.append("2 0 obj\n<< /Type /Pages /Kids [");
        for (int i = 0; i < numPages; i++) {
            pagesKids.append((4 + 2 * i)).append(" 0 R ");
        }
        pagesKids.append("] /Count ").append(numPages).append(" >>\nendobj\n");
        bos.write(pagesKids.toString().getBytes("ISO-8859-1"));

        // Objeto 3: Font (Courier con codificación WinAnsi para soportar tildes y eñes)
        offsets.add((long) bos.size());
        bos.write("3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>\nendobj\n".getBytes("ISO-8859-1"));

        // Páginas y sus Streams
        for (int p = 0; p < numPages; p++) {
            int pageObjId = 4 + 2 * p;
            int streamObjId = pageObjId + 1;

            // Objeto Page
            offsets.add((long) bos.size());
            String pageObj = pageObjId + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R >> >> /Contents " + streamObjId + " 0 R >>\nendobj\n";
            bos.write(pageObj.getBytes("ISO-8859-1"));

            // Construir contenido del stream para esta página
            StringBuilder streamContent = new StringBuilder();
            streamContent.append("BT\n");
            streamContent.append("/F1 10 Tf\n");
            streamContent.append("12 TL\n");
            streamContent.append("50 800 Td\n");

            int startLine = p * linesPerPage;
            int endLine = Math.min(startLine + linesPerPage, totalLines);
            for (int j = startLine; j < endLine; j++) {
                String line = lines[j];
                // Escapar paréntesis y barras invertidas para la cadena PDF
                String escaped = line.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
                streamContent.append("(").append(escaped).append(") Tj T*\n");
            }
            streamContent.append("ET\n");

            byte[] streamBytes = streamContent.toString().getBytes("ISO-8859-1");

            // Objeto Content Stream
            offsets.add((long) bos.size());
            bos.write((streamObjId + " 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n").getBytes("ISO-8859-1"));
            bos.write(streamBytes);
            bos.write("endstream\nendobj\n".getBytes("ISO-8859-1"));
        }

        // Tabla de referencias cruzadas (xref)
        long xrefOffset = bos.size();
        int totalObjects = 3 + 2 * numPages;
        bos.write(("xref\n0 " + (totalObjects + 1) + "\n").getBytes("ISO-8859-1"));
        bos.write("0000000000 65535 f \n".getBytes("ISO-8859-1"));
        for (int i = 0; i < offsets.size(); i++) {
            String offsetStr = String.format("%010d", offsets.get(i));
            bos.write((offsetStr + " 00000 n \n").getBytes("ISO-8859-1"));
        }

        // Trailer
        bos.write(("trailer\n<< /Size " + (totalObjects + 1) + " /Root 1 0 R >>\n").getBytes("ISO-8859-1"));
        bos.write("startxref\n".getBytes("ISO-8859-1"));
        bos.write(String.valueOf(xrefOffset).getBytes("ISO-8859-1"));
        bos.write("\n%%EOF\n".getBytes("ISO-8859-1"));

        // Guardar archivo en disco
        try (FileOutputStream fos = new FileOutputStream(destPath)) {
            fos.write(bos.toByteArray());
        }
    }
}
