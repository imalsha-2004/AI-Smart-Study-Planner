package com.aistudyplanner.app.utils;

import android.content.Context;
import android.os.Environment;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.ListItem;
import com.itextpdf.layout.properties.TextAlignment;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;

// PDF generation via iText7 — notes, summaries, compiled documents, assignments, reports
public class PdfHelper {

    public static File generateNotePdf(Context context, String title, String content, String subject) {
        try {
            String name = title.replaceAll("[^a-zA-Z0-9]", "_") + "_" + System.currentTimeMillis() + ".pdf";
            File dir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Notes");
            dir.mkdirs();
            File file = new File(dir, name);

            PdfDocument pdf = new PdfDocument(new PdfWriter(new FileOutputStream(file)));
            Document doc = new Document(pdf);
            doc.add(new Paragraph(title).setBold().setFontSize(20).setTextAlignment(TextAlignment.CENTER));
            doc.add(new Paragraph("Subject: " + subject).setFontSize(14));
            doc.add(new Paragraph("Created: " + DateUtils.formatDateTime(System.currentTimeMillis())).setFontSize(10));
            doc.add(new Paragraph("\n"));
            doc.add(new Paragraph(content).setFontSize(12));
            doc.close();
            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static File generateSummaryPdf(Context context, String title, List<String> bulletPoints) {
        try {
            String name = title.replaceAll("[^a-zA-Z0-9]", "_") + "_summary_" + System.currentTimeMillis() + ".pdf";
            File dir = StorageHelper.getExportsDir(context);
            File file = new File(dir, name);

            PdfDocument pdf = new PdfDocument(new PdfWriter(new FileOutputStream(file)));
            Document doc = new Document(pdf);
            doc.add(new Paragraph(title).setBold().setFontSize(20).setTextAlignment(TextAlignment.CENTER));
            doc.add(new Paragraph("Generated: " + DateUtils.formatDateTime(System.currentTimeMillis())).setFontSize(10));
            doc.add(new Paragraph("\n"));

            com.itextpdf.layout.element.List list = new com.itextpdf.layout.element.List();
            list.setListSymbol("•");
            for (String point : bulletPoints) {
                list.add(new ListItem(point));
            }
            doc.add(list);
            doc.close();
            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static File generateMultiNotePdf(Context context, String title, List<Map<String, String>> notes) {
        try {
            String name = title.replaceAll("[^a-zA-Z0-9]", "_") + "_compiled_" + System.currentTimeMillis() + ".pdf";
            File dir = StorageHelper.getExportsDir(context);
            File file = new File(dir, name);

            PdfDocument pdf = new PdfDocument(new PdfWriter(new FileOutputStream(file)));
            Document doc = new Document(pdf);
            doc.add(new Paragraph(title).setBold().setFontSize(22).setTextAlignment(TextAlignment.CENTER));
            doc.add(new Paragraph("Compiled: " + DateUtils.formatDateTime(System.currentTimeMillis())).setFontSize(10));
            doc.add(new Paragraph("\n"));

            for (int i = 0; i < notes.size(); i++) {
                Map<String, String> note = notes.get(i);
                doc.add(new Paragraph((i + 1) + ". " + note.get("title"))
                        .setBold().setFontSize(16));
                if (note.containsKey("subject") && note.get("subject") != null) {
                    doc.add(new Paragraph("Subject: " + note.get("subject")).setFontSize(11));
                }
                if (note.containsKey("date") && note.get("date") != null) {
                    doc.add(new Paragraph("Date: " + note.get("date")).setFontSize(10));
                }
                doc.add(new Paragraph("\n"));
                doc.add(new Paragraph(note.get("content")).setFontSize(12));
                doc.add(new Paragraph("\n---\n"));
            }
            doc.close();
            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static File generateAssignmentPdf(Context context, String title, Map<String, String> fields) {
        try {
            String name = title.replaceAll("[^a-zA-Z0-9]", "_") + "_assignment_" + System.currentTimeMillis() + ".pdf";
            File dir = StorageHelper.getExportsDir(context);
            File file = new File(dir, name);

            PdfDocument pdf = new PdfDocument(new PdfWriter(new FileOutputStream(file)));
            Document doc = new Document(pdf);
            doc.add(new Paragraph("Assignment Details").setBold().setFontSize(20).setTextAlignment(TextAlignment.CENTER));
            doc.add(new Paragraph("Exported: " + DateUtils.formatDateTime(System.currentTimeMillis())).setFontSize(10));
            doc.add(new Paragraph("\n"));

            for (Map.Entry<String, String> entry : fields.entrySet()) {
                doc.add(new Paragraph(entry.getKey() + ": ").setBold().setFontSize(12));
                doc.add(new Paragraph(entry.getValue()).setFontSize(12));
                doc.add(new Paragraph("\n"));
            }
            doc.close();
            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static File generateFileListPdf(Context context, String title, List<FileManager.FileInfo> files) {
        try {
            String name = title.replaceAll("[^a-zA-Z0-9]", "_") + "_filelist_" + System.currentTimeMillis() + ".pdf";
            File dir = StorageHelper.getExportsDir(context);
            File file = new File(dir, name);

            PdfDocument pdf = new PdfDocument(new PdfWriter(new FileOutputStream(file)));
            Document doc = new Document(pdf);
            doc.add(new Paragraph(title).setBold().setFontSize(20).setTextAlignment(TextAlignment.CENTER));
            doc.add(new Paragraph("Generated: " + DateUtils.formatDateTime(System.currentTimeMillis())).setFontSize(10));
            doc.add(new Paragraph("\n"));

            for (FileManager.FileInfo fi : files) {
                String icon = fi.isDirectory ? "[DIR] " : "[FILE] ";
                doc.add(new Paragraph(icon + fi.name).setFontSize(12));
                doc.add(new Paragraph("     Size: " + fi.sizeFormatted
                        + " | Modified: " + DateUtils.formatDateTime(fi.lastModified)).setFontSize(10));
                doc.add(new Paragraph("     Type: " + fi.mimeType).setFontSize(10));
                doc.add(new Paragraph("\n"));
            }
            doc.close();
            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static File generateAnalyticsReportPdf(Context context, Map<String, String> stats) {
        try {
            String name = "Analytics_Report_" + System.currentTimeMillis() + ".pdf";
            File dir = StorageHelper.getExportsDir(context);
            File file = new File(dir, name);

            PdfDocument pdf = new PdfDocument(new PdfWriter(new FileOutputStream(file)));
            Document doc = new Document(pdf);
            doc.add(new Paragraph("Study Analytics Report").setBold().setFontSize(22).setTextAlignment(TextAlignment.CENTER));
            doc.add(new Paragraph("Generated: " + DateUtils.formatDateTime(System.currentTimeMillis())).setFontSize(10));
            doc.add(new Paragraph("\n---\n"));

            for (Map.Entry<String, String> entry : stats.entrySet()) {
                doc.add(new Paragraph(entry.getKey()).setBold().setFontSize(13));
                doc.add(new Paragraph(entry.getValue()).setFontSize(12));
                doc.add(new Paragraph("\n"));
            }
            doc.close();
            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
