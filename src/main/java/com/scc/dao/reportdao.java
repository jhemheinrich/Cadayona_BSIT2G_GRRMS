package com.scc.dao;

import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;

public class reportdao {

    public static class ReportSummary {
        public String date = LocalDate.now().toString();
        public int dailyReservations;
        public int availableRooms;
        public int occupiedRooms;
        public int cancelledReservations;
        public int totalReservations;
    }

    public ReportSummary getDailySummary() {
        ReportSummary summary = new ReportSummary();
        try (Connection conn = databaseconnection.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) FROM Reservations WHERE DATE(Created_At) = DATE('now', 'localtime')");
            if (rs1.next()) {
                summary.dailyReservations = rs1.getInt(1);
            }

            ResultSet rs2 = stmt.executeQuery("SELECT COUNT(*) FROM Rooms WHERE Room_Status = 'Available'");
            if (rs2.next()) {
                summary.availableRooms = rs2.getInt(1);
            }

            ResultSet rs3 = stmt.executeQuery("SELECT COUNT(*) FROM Rooms WHERE Room_Status = 'Occupied'");
            if (rs3.next()) {
                summary.occupiedRooms = rs3.getInt(1);
            }

            ResultSet rs4 = stmt.executeQuery("SELECT COUNT(*) FROM Reservations WHERE Reservation_Status = 'Cancelled'");
            if (rs4.next()) {
                summary.cancelledReservations = rs4.getInt(1);
            }

            ResultSet rs5 = stmt.executeQuery("SELECT COUNT(*) FROM Reservations");
            if (rs5.next()) {
                summary.totalReservations = rs5.getInt(1);
            }

        } catch (Exception e) {
            System.err.println("Report generation error: " + e.getMessage());
        }
        return summary;
    }

    public void displayReport() {
        ReportSummary s = getDailySummary();
        System.out.println("\n============================================================");
        System.out.println("  DAILY RESORT RESERVATION & ROOM OCCUPANCY SUMMARY REPORT  ");
        System.out.println("  Report Date: " + s.date);
        System.out.println("============================================================");
        System.out.printf("  Daily Reservations (Today) : %d%n", s.dailyReservations);
        System.out.printf("  Available Rooms            : %d%n", s.availableRooms);
        System.out.printf("  Occupied Rooms             : %d%n", s.occupiedRooms);
        System.out.printf("  Cancelled Reservations     : %d%n", s.cancelledReservations);
        System.out.printf("  Total Reservations         : %d%n", s.totalReservations);
        System.out.println("============================================================\n");
    }

    public void exportToCSV(String filename) {
        ReportSummary s = getDailySummary();
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("Report Date,Daily Reservations,Available Rooms,Occupied Rooms,Cancelled Reservations,Total Reservations");
            pw.printf("%s,%d,%d,%d,%d,%d%n",
                    s.date, s.dailyReservations, s.availableRooms, s.occupiedRooms, s.cancelledReservations, s.totalReservations);
            System.out.println("[SUCCESS] Exported CSV report to: " + filename);
        } catch (Exception e) {
            System.err.println("[ERROR] CSV Export failed: " + e.getMessage());
        }
    }

    public void exportToExcel(String filename) {
        ReportSummary s = getDailySummary();
        String xmlContent = "<?xml version=\"1.0\"?>\n" +
                "<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\"\n" +
                " xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">\n" +
                " <Worksheet ss:Name=\"Daily Occupancy Report\">\n" +
                "  <Table>\n" +
                "   <Row>\n" +
                "    <Cell><Data ss:Type=\"String\">Report Date</Data></Cell>\n" +
                "    <Cell><Data ss:Type=\"String\">Daily Reservations</Data></Cell>\n" +
                "    <Cell><Data ss:Type=\"String\">Available Rooms</Data></Cell>\n" +
                "    <Cell><Data ss:Type=\"String\">Occupied Rooms</Data></Cell>\n" +
                "    <Cell><Data ss:Type=\"String\">Cancelled Reservations</Data></Cell>\n" +
                "    <Cell><Data ss:Type=\"String\">Total Reservations</Data></Cell>\n" +
                "   </Row>\n" +
                String.format(
                        "   <Row>\n" +
                                "    <Cell><Data ss:Type=\"String\">%s</Data></Cell>\n" +
                                "    <Cell><Data ss:Type=\"Number\">%d</Data></Cell>\n" +
                                "    <Cell><Data ss:Type=\"Number\">%d</Data></Cell>\n" +
                                "    <Cell><Data ss:Type=\"Number\">%d</Data></Cell>\n" +
                                "    <Cell><Data ss:Type=\"Number\">%d</Data></Cell>\n" +
                                "    <Cell><Data ss:Type=\"Number\">%d</Data></Cell>\n" +
                                "   </Row>\n",
                        s.date, s.dailyReservations, s.availableRooms, s.occupiedRooms, s.cancelledReservations, s.totalReservations
                ) +
                "  </Table>\n" +
                " </Worksheet>\n" +
                "</Workbook>";

        try (FileOutputStream fos = new FileOutputStream(filename)) {
            fos.write(xmlContent.getBytes(StandardCharsets.UTF_8));
            System.out.println("[SUCCESS] Exported Excel report to: " + filename);
        } catch (Exception e) {
            System.err.println("[ERROR] Excel Export failed: " + e.getMessage());
        }
    }

    public void exportToPDF(String filename) {
        ReportSummary s = getDailySummary();
        String[] lines = {
                "GRAND RESORT RESERVATION & MANAGEMENT SYSTEM",
                "Daily Resort Reservation & Room Occupancy Summary Report",
                "Report Date: " + s.date,
                "--------------------------------------------------------",
                "Daily Reservations (Today) : " + s.dailyReservations,
                "Available Rooms            : " + s.availableRooms,
                "Occupied Rooms             : " + s.occupiedRooms,
                "Cancelled Reservations     : " + s.cancelledReservations,
                "Total Reservations         : " + s.totalReservations
        };

        try (FileOutputStream fos = new FileOutputStream(filename)) {
            StringBuilder contentStream = new StringBuilder("BT\n/F1 12 Tf\n50 750 Td\n18 TL\n");
            for (String line : lines) {
                contentStream.append("(").append(line).append(") Tj\nT*\n");
            }
            contentStream.append("ET\n");
            byte[] streamBytes = contentStream.toString().getBytes(StandardCharsets.US_ASCII);

            String pdf = "%PDF-1.4\n" +
                    "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n" +
                    "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n" +
                    "3 0 obj << /Type /Page /Parent 2 0 R /Resources << /Font << /F1 4 0 R >> >> /MediaBox [0 0 612 792] /Contents 5 0 R >> endobj\n" +
                    "4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Courier >> endobj\n" +
                    "5 0 obj << /Length " + streamBytes.length + " >> stream\n" +
                    contentStream.toString() +
                    "endstream endobj\n" +
                    "xref\n0 6\n0000000000 65535 f \n0000000009 00000 n \n0000000058 00000 n \n0000000115 00000 n \n0000000241 00000 n \n0000000311 00000 n \n" +
                    "trailer << /Size 6 /Root 1 0 R >>\nstartxref\n" + (365 + streamBytes.length) + "\n%%EOF";

            fos.write(pdf.getBytes(StandardCharsets.US_ASCII));
            System.out.println("[SUCCESS] Exported PDF report to: " + filename);
        } catch (Exception e) {
            System.err.println("[ERROR] PDF Export failed: " + e.getMessage());
        }
    }
}