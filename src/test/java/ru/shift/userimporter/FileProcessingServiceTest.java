package ru.shift.userimporter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.shift.userimporter.core.model.file.File;
import ru.shift.userimporter.core.model.file.FileStatistic;
import ru.shift.userimporter.core.model.file.FileStatus;
import ru.shift.userimporter.core.model.user.User;
import ru.shift.userimporter.core.repository.FileErrorRepository;
import ru.shift.userimporter.core.repository.FileRepository;
import ru.shift.userimporter.core.repository.UserRepository;
import ru.shift.userimporter.core.service.FileProcessingService;
import ru.shift.userimporter.core.util.FileValidator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileProcessingServiceTest {

    @Mock
    private FileErrorRepository errorRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private FileRepository fileRepository;
    @InjectMocks
    private FileProcessingService service;
    @TempDir
    Path tempDir;

    @Test
    void validRow_insertsNewUser() throws IOException {
        Path csv = tempDir.resolve("users.csv");
        Files.writeString(csv, "Джон,Доо,Дональдович,john.doe@shift.com,79135553535,2000-01-01");

        when(userRepository.findByPhone("79135553535")).thenReturn(Optional.empty());
        when(fileRepository.findById(1L))
                .thenReturn(Optional.of(new File(1L, "users.csv", csv.toString(), FileStatus.IN_PROGRESS, new FileStatistic())));

        service = new FileProcessingService(new FileValidator(), errorRepository, userRepository, fileRepository);
        service.processFileAsync(1L, csv.toString());

        verify(userRepository).save(any(User.class));

        ArgumentCaptor<File> fileCaptor = ArgumentCaptor.forClass(File.class);
        verify(fileRepository).save(fileCaptor.capture());
        assertThat(fileCaptor.getValue().getStatus()).isEqualTo(FileStatus.DONE);
        assertThat(fileCaptor.getValue().getFileStatistic().getInsertedRows()).isEqualTo(1);
    }

    @Test
    void existingPhone_updatesUser() throws IOException {
        Path csv = tempDir.resolve("users.csv");
        Files.writeString(csv, "Джон,Доо,Дональдович,john.doe@shift.com,79135553535,2000-01-01");

        User existing = new User();

        when(userRepository.findByPhone("79135553535")).thenReturn(Optional.of(existing));
        when(fileRepository.findById(1L))
                .thenReturn(Optional.of(new File(1L, "users.csv", csv.toString(), FileStatus.IN_PROGRESS, new FileStatistic())));

        service = new FileProcessingService(new FileValidator(), errorRepository, userRepository, fileRepository);
        service.processFileAsync(1L, csv.toString());

        verify(userRepository).save(existing);
        assertThat(existing.getFirstName()).isEqualTo("Джон");
    }

    @Test
    void invalidRow_savesFileErrorInsteadOfUser() throws IOException {
        Path csv = tempDir.resolve("users.csv");
        Files.writeString(csv, "John,Доо,Дональдович,john.doe@shift.com,79135553535,2000-01-01");

        when(fileRepository.findById(1L))
                .thenReturn(Optional.of(new File(1L, "users.csv", csv.toString(), FileStatus.IN_PROGRESS, new FileStatistic())));

        service = new FileProcessingService(new FileValidator(), errorRepository, userRepository, fileRepository);
        service.processFileAsync(1L, csv.toString());

        verify(errorRepository).save(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void missingFile_marksStatusFailed() {
        String missingPath = tempDir.resolve("missing.csv").toString();

        when(fileRepository.findById(1L))
                .thenReturn(Optional.of(new File(1L, "users.csv", missingPath, FileStatus.IN_PROGRESS, new FileStatistic())));

        service = new FileProcessingService(new FileValidator(), errorRepository, userRepository, fileRepository);

        assertThrows(RuntimeException.class, () -> service.processFileAsync(1L, missingPath));

        ArgumentCaptor<File> fileCaptor = ArgumentCaptor.forClass(File.class);
        verify(fileRepository).save(fileCaptor.capture());
        assertThat(fileCaptor.getValue().getStatus()).isEqualTo(FileStatus.FAILED);
    }
}