package com.fundoonotes.batch;

/*
Add Batch jobs for imports: read notes from an Excel file.
*/
// One row of the Excel sheet: Title | Description | Color | Reminder
public record NoteExcelRow(int rowNumber, String title, String description, String color, String reminder) {
}
