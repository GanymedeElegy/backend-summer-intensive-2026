package ru.shift.userimporter;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import ru.shift.userimporter.core.exception.ValidationFileException;
import ru.shift.userimporter.core.service.FileStorageService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileStorageServiceTest {

    private final FileStorageService service = new FileStorageService();

    @Test
    void validCsvFile_isSavedAndPathReturned() {
        MockMultipartFile file = new MockMultipartFile("file", "users.csv", "csv", "data".getBytes());
        String path = service.storageFile(file);
        assertThat(path).contains("users.csv");
    }

    @Test
    void emptyFilename_throwsValidationException() {
        MockMultipartFile file = new MockMultipartFile("file", "", "csv", "data".getBytes());
        assertThatThrownBy(() -> service.storageFile(file)).isInstanceOf(ValidationFileException.class);
    }

    @Test
    void fileWithoutExtension_throwsValidationException() {
        MockMultipartFile file = new MockMultipartFile("file", "users", "csv", "data".getBytes());
        assertThatThrownBy(() -> service.storageFile(file)).isInstanceOf(ValidationFileException.class);
    }

    @Test
    void wrongExtension_throwsValidationException() {
        MockMultipartFile file = new MockMultipartFile("file", "users.txt", "csv", "data".getBytes());
        assertThatThrownBy(() -> service.storageFile(file)).isInstanceOf(ValidationFileException.class);
    }
}
