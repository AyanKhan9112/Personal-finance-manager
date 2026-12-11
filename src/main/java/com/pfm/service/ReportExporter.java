package com.pfm.service;

import com.pfm.model.Expense;
import java.util.List;

/** One download format. Add a format by adding an implementation. */
public interface ReportExporter {
    String contentType();

    String fileName();

    String export(List<Expense> expenses);
}
