package ru.shift.userimporter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import ru.shift.userimporter.api.dto.ClientResponse;
import ru.shift.userimporter.api.dto.DetailedFileStatistic;
import ru.shift.userimporter.api.dto.FileResponse;
import ru.shift.userimporter.core.exception.FileNotFoundException;
import ru.shift.userimporter.core.exception.InvalidFileStatusException;
import ru.shift.userimporter.core.model.error.ErrorCode;
import ru.shift.userimporter.core.model.error.FileError;
import ru.shift.userimporter.core.model.error.ProcessingError;
import ru.shift.userimporter.core.model.file.File;
import ru.shift.userimporter.core.model.file.FileStatistic;
import ru.shift.userimporter.core.model.file.FileStatus;
import ru.shift.userimporter.core.model.user.User;
import ru.shift.userimporter.core.repository.FileErrorRepository;
import ru.shift.userimporter.core.repository.FileRepository;
import ru.shift.userimporter.core.repository.UserRepository;
import ru.shift.userimporter.core.service.FileProcessingService;
import ru.shift.userimporter.core.service.FileServiceImpl;
import ru.shift.userimporter.core.service.FileStorageService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileServiceImplTest {

    @Mock
    private FileRepository fileRepository;
    @Mock
    private FileStorageService fileStorageService;
    @Mock
    private FileProcessingService fileProcessingService;
    @Mock
    private FileErrorRepository errorRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private FileServiceImpl service;
    @TempDir
    Path tempDir;

    @Test
    void uploadAndGetId_savesFileWithNewStatus() {
        service = new FileServiceImpl(fileRepository, fileStorageService,
                fileProcessingService, errorRepository, userRepository);

        MockMultipartFile multipartFile = new MockMultipartFile("file", "users.csv", "text/csv", "data".getBytes());
        when(fileStorageService.storageFile(multipartFile)).thenReturn("/uploads/users.csv");
        when(fileRepository.save(any(File.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.uploadAndGetId(multipartFile);

        verify(fileRepository).save(argThat(f -> f.getStatus() == FileStatus.NEW));
    }

    @Test
    void getAllFiles_returnsMappedList() {
        File file = new File(1L, "users.csv", "path.csv", FileStatus.DONE, new FileStatistic(5, 0, 0));
        when(fileRepository.findAll()).thenReturn(List.of(file));

        service = new FileServiceImpl(fileRepository, fileStorageService,
                fileProcessingService, errorRepository, userRepository);

        List<FileResponse> result = service.getAllFiles();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).status()).isEqualTo(FileStatus.DONE);
    }

    @Test
    void processFile_fileNotFound_throwsException() {
        when(fileRepository.findById(1L)).thenReturn(Optional.empty());

        service = new FileServiceImpl(fileRepository, fileStorageService,
                fileProcessingService, errorRepository, userRepository);

        assertThatThrownBy(() -> service.processFile(1L)).isInstanceOf(FileNotFoundException.class);
    }

    @Test
    void processFile_fileMissingOnDisk_throwsException() {
        File file = new File(1L, "users.csv", tempDir.resolve("missing.csv").toString(), FileStatus.NEW, new FileStatistic());
        when(fileRepository.findById(1L)).thenReturn(Optional.of(file));

        service = new FileServiceImpl(fileRepository, fileStorageService,
                fileProcessingService, errorRepository, userRepository);

        assertThatThrownBy(() -> service.processFile(1L)).isInstanceOf(FileNotFoundException.class);
    }

    @Test
    void processFile_wrongStatus_throwsException() throws IOException {
        Path csv = Files.createFile(tempDir.resolve("users.csv"));

        File file = new File(1L, "users.csv", csv.toString(), FileStatus.DONE, new FileStatistic());
        when(fileRepository.findById(1L)).thenReturn(Optional.of(file));

        service = new FileServiceImpl(fileRepository, fileStorageService,
                fileProcessingService, errorRepository, userRepository);

        assertThatThrownBy(() -> service.processFile(1L)).isInstanceOf(InvalidFileStatusException.class);
    }

    @Test
    void processFile_valid_startsAsyncProcessing() throws IOException {
        Path csv = Files.createFile(tempDir.resolve("users.csv"));

        File file = new File(1L, "users.csv", csv.toString(), FileStatus.NEW, new FileStatistic());
        when(fileRepository.findById(1L)).thenReturn(Optional.of(file));

        service = new FileServiceImpl(fileRepository, fileStorageService,
                fileProcessingService, errorRepository, userRepository);

        service.processFile(1L);

        verify(fileRepository).save(argThat(f -> f.getStatus() == FileStatus.IN_PROGRESS));
        verify(fileProcessingService).processFileAsync(1L, csv.toString());
    }

    @Test
    void getDetailedFileStatistic_returnsStatisticWithErrors() {
        FileStatistic statistic = new FileStatistic(3, 1, 1);
        File file = new File(1L, "users.csv", "path.csv", FileStatus.DONE, statistic);
        when(fileRepository.findById(1L)).thenReturn(Optional.of(file));

        FileError fileError = new FileError(1L, 1L, new ProcessingError(4, ErrorCode.INVALID_EMAIL, "bad email"), "raw");
        when(errorRepository.findByFileId(1L)).thenReturn(List.of(fileError));

        service = new FileServiceImpl(fileRepository, fileStorageService,
                fileProcessingService, errorRepository, userRepository);

        DetailedFileStatistic result = service.getDetailedFileStatistic(1L);

        assertThat(result.fileStatistic()).isEqualTo(statistic);
        assertThat(result.processingError()).hasSize(1);
    }

    @Test
    void getDetailedFileStatistic_fileNotFound_throwsException() {
        when(fileRepository.findById(1L)).thenReturn(Optional.empty());

        service = new FileServiceImpl(fileRepository, fileStorageService,
                fileProcessingService, errorRepository, userRepository);

        assertThatThrownBy(() -> service.getDetailedFileStatistic(1L)).isInstanceOf(FileNotFoundException.class);
    }

    @Test
    void getAllUsers_returnsMappedList() {
        User user = new User();
        user.setPhone("79135553535");
        user.setFirstName("Джон");
        user.setLastName("Доо");
        user.setEmail("john.doe@shift.ru");
        user.setBirthDate(LocalDate.of(2000, 1, 1));
        user.setCreatedAt(Timestamp.valueOf("2026-07-09 00:00:00"));
        user.setUpdatedAt(Timestamp.valueOf("2026-07-09 00:00:00"));
        when(userRepository.findAll()).thenReturn(List.of(user));

        service = new FileServiceImpl(fileRepository, fileStorageService,
                fileProcessingService, errorRepository, userRepository);

        List<ClientResponse> result = service.getAllUsers();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).phone()).isEqualTo("79135553535");
    }
}