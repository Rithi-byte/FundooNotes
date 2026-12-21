package com.fundoonotes.batch;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

// Reads the first sheet with Apache POI. Row 1 is the header and is skipped
public final class ExcelNoteReader {

    private static final DataFormatter FORMATTER = new DataFormatter();
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ExcelNoteReader() {
    }

    public static List<NoteExcelRow> readRows(String filePath) {
        List<NoteExcelRow> rows = new ArrayList<>();
        try (Workbook workbook = WorkbookFactory.create(new File(filePath), null, true)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) {
                    continue;
                }
                String title = text(row.getCell(0));
                String description = text(row.getCell(1));
                String color = text(row.getCell(2));
                String reminder = text(row.getCell(3));
                if (title.isEmpty() && description.isEmpty() && color.isEmpty() && reminder.isEmpty()) {
                    continue;
                }
                rows.add(new NoteExcelRow(row.getRowNum() + 1, title, description, color, reminder));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the Excel file: " + e.getMessage(), e);
        }
        return rows;
    }

    private static String text(Cell cell) {
        if (cell == null) {
            return "";
        }
        // A date typed in Excel is a number internally
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().format(DATE_TIME);
        }
        return FORMATTER.formatCellValue(cell).trim();
    }
}
