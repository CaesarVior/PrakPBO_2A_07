package com.fintrack.service.export;

import com.fintrack.model.Transaction;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * ISP + DIP: Abstraction for exporting financial transactions to a file format.
 */
public interface ReportExporter {
    void export(List<Transaction> transactions, File targetFile) throws IOException;
}
