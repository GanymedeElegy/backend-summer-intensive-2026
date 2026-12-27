package ru.shift.userimporter.core.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import ru.shift.userimporter.core.model.error.FileError;
import ru.shift.userimporter.core.model.error.ProcessingError;
import ru.shift.userimporter.core.model.file.File;
import ru.shift.userimporter.core.model.file.FileStatistic;
import ru.shift.userimporter.core.model.file.FileStatus;
import ru.shift.userimporter.core.model.user.User;
import ru.shift.userimporter.core.repository.FileErrorRepository;
import ru.shift.userimporter.core.repository.FileRepository;
import ru.shift.userimporter.core.repository.UserRepository;
import ru.shift.userimporter.core.util.FileValidator;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileProcessingService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final FileValidator fileValidator;
    private final FileErrorRepository errorRepository;
    private final UserRepository userRepository;
    private final FileRepository fileRepository;


    @Async
    public void processFileAsync(long fileId, String filePath) {
        int inserted = 0;
        int updated = 0;
        int errorsCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath, StandardCharsets.UTF_8))) {
            String line;
            int rowNumber = 0;

            while ((line = reader.readLine()) != null) {
                rowNumber++;

                if (line.trim().isEmpty()) {
                    errorsCount++;
                    continue;
                }
                String[] columns = line.split(",", -1);
                List<ProcessingError> errors = fileValidator.validate(columns, rowNumber);
                if (!errors.isEmpty()) {
                    saveErrors(fileId, errors, line);
                    errorsCount++;
                    continue;
                }
                boolean wasUpdate = upsertUser(columns);
                if (wasUpdate) updated++;
                else inserted++;
            }
            finishProcessing(fileId, FileStatus.DONE, inserted, updated, errorsCount);
        } catch (IOException e) {
            finishProcessing(fileId, FileStatus.FAILED, inserted, updated, errorsCount);
            throw new RuntimeException("Couldn't close reader. Error: " + e.getMessage());
        } catch (Exception e) {
            finishProcessing(fileId, FileStatus.FAILED, inserted, updated, errorsCount);
        }
    }

    private void saveErrors(long fileId, List<ProcessingError> errors, String rawLine) {
        for (ProcessingError processingError : errors) {
            FileError fileError = new FileError();
            fileError.setFileId(fileId);
            fileError.setProcessingError(processingError);
            fileError.setRawData(rawLine);
            errorRepository.save(fileError);
        }
    }

    private boolean upsertUser(String[] columns) {
        String phone = columns[4].trim();
        String middleName = columns[2].trim();

        return userRepository.findByPhone(phone)
                .map(existing -> {
                    existing.setFirstName(columns[0].trim());
                    existing.setLastName(columns[1].trim());
                    existing.setMiddleName(middleName.isEmpty() ? null : middleName);
                    existing.setEmail(columns[3].trim());
                    existing.setBirthDate(LocalDate.parse(columns[5].trim(), DATE_FORMAT));
                    userRepository.save(existing);
                    return true;
                })
                .orElseGet(() -> {
                    User user = new User();
                    user.setFirstName(columns[0].trim());
                    user.setLastName(columns[1].trim());
                    user.setMiddleName(middleName.isEmpty() ? null : middleName);
                    user.setEmail(columns[3].trim());
                    user.setPhone(phone);
                    user.setBirthDate(LocalDate.parse(columns[5].trim(), DATE_FORMAT));
                    userRepository.save(user);
                    return false;
                });
    }

    private void finishProcessing(long fileId, FileStatus status, int inserted, int updated, int errorsCount) {
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new IllegalStateException("File is missing when processing: " + fileId));
        file.setStatus(status);
        file.setFileStatistic(new FileStatistic(inserted, updated, errorsCount));
        fileRepository.save(file);
    }
}
