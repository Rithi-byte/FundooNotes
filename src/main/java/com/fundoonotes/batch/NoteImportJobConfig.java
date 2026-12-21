package com.fundoonotes.batch;

import com.fundoonotes.entity.Note;
import com.fundoonotes.repository.NoteRepository;
import com.fundoonotes.repository.UserRepository;
import com.fundoonotes.util.NoteMapper;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

// Job -> Step -> reader (Excel rows) -> processor (check and convert) -> writer (save)
@Slf4j
@Configuration
public class NoteImportJobConfig {

    public static final String JOB_NAME = "importNotesJob";
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Bean
    public Job importNotesJob(JobRepository jobRepository, Step noteImportStep) {
        return new JobBuilder(JOB_NAME, jobRepository)
                .start(noteImportStep)
                .build();
    }

    // Rows are handled in chunks of 20: each chunk is saved in one transaction
    @Bean
    public Step noteImportStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               ItemReader<NoteExcelRow> noteExcelReader,
                               ItemProcessor<NoteExcelRow, Note> noteRowProcessor,
                               ItemWriter<Note> noteWriter) {
        return new StepBuilder("noteImportStep", jobRepository)
                .<NoteExcelRow, Note>chunk(20)
                .transactionManager(transactionManager)
                .reader(noteExcelReader)
                .processor(noteRowProcessor)
                .writer(noteWriter)
                .build();
    }

    // @StepScope: a new reader for every run, made with that run's file path
    @Bean
    @StepScope
    public ItemReader<NoteExcelRow> noteExcelReader(@Value("#{jobParameters['filePath']}") String filePath) {
        return new ListItemReader<>(ExcelNoteReader.readRows(filePath));
    }

    // Returns null for a bad row: Spring Batch then skips it and counts it as filtered
    @Bean
    @StepScope
    public ItemProcessor<NoteExcelRow, Note> noteRowProcessor(@Value("#{jobParameters['userId']}") Long userId,
                                                              UserRepository userRepository) {
        return row -> {
            if (row.title().isEmpty()) {
                log.warn("Row {} skipped: title is empty", row.rowNumber());
                return null;
            }
            if (row.title().length() > 200 || row.description().length() > 5000) {
                log.warn("Row {} skipped: title or description is too long", row.rowNumber());
                return null;
            }
            String color = row.color().isEmpty() ? NoteMapper.DEFAULT_COLOR : row.color().toLowerCase();
            if (!color.matches("^#[0-9a-f]{6}$")) {
                log.warn("Row {} skipped: color {} is not like #ffffff", row.rowNumber(), row.color());
                return null;
            }
            Note note = new Note();
            note.setTitle(row.title());
            note.setDescription(row.description().isEmpty() ? null : row.description());
            note.setColor(color);
            if (!row.reminder().isEmpty()) {
                try {
                    note.setReminder(LocalDateTime.parse(row.reminder(), DATE_TIME));
                } catch (DateTimeParseException e) {
                    log.warn("Row {} skipped: reminder {} is not like 2027-01-15 09:30", row.rowNumber(), row.reminder());
                    return null;
                }
            }
            note.setUser(userRepository.getReferenceById(userId));
            return note;
        };
    }

    @Bean
    public ItemWriter<Note> noteWriter(NoteRepository noteRepository) {
        return chunk -> noteRepository.saveAll(chunk.getItems());
    }
}
