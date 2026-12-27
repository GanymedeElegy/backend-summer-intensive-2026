package ru.shift.userimporter.core.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.shift.userimporter.core.exception.ValidationFileException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    public String storageFile(MultipartFile file) {
        validateFile(file);

        String uploadDir = "uploads";
        Path path = Paths.get(uploadDir);

        String originalFilename = file.getOriginalFilename();
        String uniqueFilename = UUID.randomUUID() + "_" + originalFilename;
        try (var inputStream = file.getInputStream()) {
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
            Path filePath = path.resolve(uniqueFilename);
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
            return filePath.toString();
        } catch (IOException e) {
            throw new RuntimeException("Can't save the file");
        }
    }

    private void validateFile(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new ValidationFileException("Filename cannot be empty");
        }

        int lastIndex = originalFilename.lastIndexOf(".");
        if (lastIndex == -1 || lastIndex == originalFilename.length() - 1) {
            throw new ValidationFileException("File without type");
        }

        String fileType = originalFilename.substring(lastIndex + 1).toLowerCase();
        if (!fileType.equals("csv")) {
            throw new ValidationFileException("Unexpected type of file. Accepted CSV only");
        }
    }
}
