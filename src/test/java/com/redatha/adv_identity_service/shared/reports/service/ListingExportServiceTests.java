package com.redatha.adv_identity_service.shared.reports.service;

import com.redatha.adv_identity_service.shared.reports.dto.ListingExportRequestDTO;
import com.redatha.adv_identity_service.shared.reports.generator.JasperReportGenerator;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListingExportServiceTests {

    private final ListingExportService service = new ListingExportService(new JasperReportGenerator());

    @Test
    void exportGeneratesReadableWorkbookWithTitleColumnsAndRows() throws Exception {
        byte[] file = service.exportExcel(validRequest());

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(file))) {
            assertEquals(1, workbook.getNumberOfSheets());
            List<String> values = new ArrayList<>();
            DataFormatter formatter = new DataFormatter();
            for (Row row : workbook.getSheetAt(0)) {
                row.forEach(cell -> values.add(formatter.formatCellValue(cell)));
            }
            assertTrue(values.containsAll(List.of("Usuários", "Nome", "E-mail", "Ativo",
                    "João Teste", "joao@example.test", "Sim")));
        }
    }

    @Test
    void exportRejectsMissingRequestOrTitle() {
        assertThrows(IllegalArgumentException.class, () -> service.exportExcel(null));
        ListingExportRequestDTO request = validRequest();
        request.setTitle(" ");
        assertThrows(IllegalArgumentException.class, () -> service.exportExcel(request));
    }

    @Test
    void exportRejectsMissingColumns() {
        ListingExportRequestDTO request = validRequest();
        request.setColumns(Collections.emptyList());
        assertThrows(IllegalArgumentException.class, () -> service.exportExcel(request));
    }

    @Test
    void exportRejectsMissingRows() {
        ListingExportRequestDTO request = validRequest();
        request.setRows(null);
        assertThrows(IllegalArgumentException.class, () -> service.exportExcel(request));
    }

    private ListingExportRequestDTO validRequest() {
        ListingExportRequestDTO request = new ListingExportRequestDTO();
        request.setTitle(" Usuários ");
        request.setColumns(List.of("Nome", "E-mail", "Ativo"));
        request.setRows(List.of(Map.of("column0", "João Teste",
                "column1", "joao@example.test", "column2", "Sim")));
        return request;
    }
}
