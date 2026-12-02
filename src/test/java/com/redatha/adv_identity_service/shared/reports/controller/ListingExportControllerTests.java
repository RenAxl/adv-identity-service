package com.redatha.adv_identity_service.shared.reports.controller;

import com.redatha.adv_identity_service.shared.reports.generator.JasperReportGenerator;
import com.redatha.adv_identity_service.shared.reports.service.ListingExportService;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ListingExportController.class)
@Import({ListingExportService.class, JasperReportGenerator.class})
class ListingExportControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void exportReturnsXlsxAttachmentFromJson() throws Exception {
        byte[] file = mockMvc.perform(post("/listing-exports/excel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Usuários\",\"columns\":[\"Nome\"],"
                                + "\"rows\":[{\"column0\":\"João Teste\"}]}"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=listagem.xlsx"))
                .andReturn().getResponse().getContentAsByteArray();

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(file))) {
            List<String> values = new ArrayList<>();
            DataFormatter formatter = new DataFormatter();
            for (Row row : workbook.getSheetAt(0)) {
                row.forEach(cell -> values.add(formatter.formatCellValue(cell)));
            }
            assertTrue(values.containsAll(List.of("Usuários", "Nome", "João Teste")));
        }
    }
}
