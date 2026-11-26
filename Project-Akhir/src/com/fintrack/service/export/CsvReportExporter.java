package com.fintrack.service.export;

import com.fintrack.model.Transaction;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class CsvReportExporter implements ReportExporter {
    @Override
    public void export(List<Transaction> transactions, File targetFile) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile, StandardCharsets.UTF_8))) {
            writer.write("ID,Tanggal,Judul,Tipe,Kategori,Nominal,Catatan");
            writer.newLine();
            for (Transaction t : transactions) {
                writer.write(String.format("%s,%s,%s,%s,%s,%.0f,%s",
                        escapeCsv(t.getId()),
                        t.getDate(),
                        escapeCsv(t.getTitle()),
                        t.getType().getLabel(),
                        escapeCsv(t.getCategory().getDisplayName()),
                        t.getAmount(),
                        escapeCsv(t.getNotes())));
                writer.newLine();
            }
        }
    }

    private String escapeCsv(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }
}
