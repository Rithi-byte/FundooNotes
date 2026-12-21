package com.fundoonotes.service;

import com.fundoonotes.dto.response.ImportJobResponseDto;
import com.fundoonotes.exception.BadRequestException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

// Saves the uploaded file and runs the import job
@Slf4j
@Service
@RequiredArgsConstructor
public class NoteImportService {

    private final JobOperator jobOperator;
    private final JobRepository jobRepository;
    private final Job importNotesJob;

    @CacheEvict(value = "notes", key = "#userId")
    public ImportJobResponseDto importNotes(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Choose an Excel file to upload");
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!name.endsWith(".xlsx")) {
            throw new BadRequestException("Only .xlsx files can be imported");
        }
        Path temp = null;
        try {
            temp = Files.createTempFile("fundoo-import-", ".xlsx");
            file.transferTo(temp);
            JobParameters parameters = new JobParametersBuilder()
                    .addString("filePath", temp.toAbsolutePath().toString())
                    .addLong("userId", userId)
                    .addLong("startedAt", System.currentTimeMillis())
                    .toJobParameters();
            // Runs now and returns when the job has finished
            JobExecution execution = jobOperator.start(importNotesJob, parameters);
            log.info("Import job {} for user {} finished: {}", execution.getId(), userId, execution.getStatus());
            return toResponse(execution);
        } catch (IOException e) {
            throw new BadRequestException("Could not read the uploaded file");
        } catch (Exception e) {
            if (e instanceof BadRequestException bad) {
                throw bad;
            }
            log.error("Import job could not start", e);
            throw new IllegalStateException("Import job could not start", e);
        } finally {
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException e) {
                    log.warn("Could not delete {}", temp);
                }
            }
        }
    }

    // Status of an earlier import, only for the user who started it
    public ImportJobResponseDto getStatus(Long userId, Long jobId) {
        JobExecution execution = jobRepository.getJobExecution(jobId);
        if (execution == null || !userId.equals(execution.getJobParameters().getLong("userId"))) {
            throw new BadRequestException("No import job with id " + jobId);
        }
        return toResponse(execution);
    }

    private ImportJobResponseDto toResponse(JobExecution execution) {
        long read = 0;
        long written = 0;
        long filtered = 0;
        for (StepExecution step : execution.getStepExecutions()) {
            read += step.getReadCount();
            written += step.getWriteCount();
            filtered += step.getFilterCount();
        }
        String message;
        if (execution.getStatus() == BatchStatus.COMPLETED) {
            message = written + " note(s) imported, " + filtered + " row(s) skipped";
        } else {
            message = execution.getAllFailureExceptions().stream()
                    .map(t -> t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage())
                    .findFirst().orElse("Import did not complete");
        }
        return new ImportJobResponseDto(execution.getId(), execution.getStatus().name(), read, written, filtered, message);
    }
}
