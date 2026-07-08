package ru.shift.userimporter.core.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.shift.userimporter.api.dto.ClientResponse;
import ru.shift.userimporter.api.dto.DetailedFileStatistic;
import ru.shift.userimporter.api.dto.FileIdResponse;
import ru.shift.userimporter.api.dto.FileResponse;
import ru.shift.userimporter.core.exception.FileNotFoundException;
import ru.shift.userimporter.core.exception.InvalidFileStatusException;
import ru.shift.userimporter.core.model.error.FileError;
import ru.shift.userimporter.core.model.error.ProcessingError;
import ru.shift.userimporter.core.model.file.File;
import ru.shift.userimporter.core.model.file.FileStatus;
import ru.shift.userimporter.core.model.user.User;
import ru.shift.userimporter.core.repository.FileErrorRepository;
import ru.shift.userimporter.core.repository.FileRepository;
import ru.shift.userimporter.core.repository.UserRepository;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileServiceImpl implements FileService {

    private final FileRepository fileRepository;
    private final FileStorageService fileStorageService;
    private final FileProcessingService fileProcessingService;
    private final FileErrorRepository fileErrorRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public FileIdResponse uploadAndGetId(MultipartFile multipartFile) {
        File file = new File();
        file.setStoragePath(fileStorageService.storageFile(multipartFile));
        file.setOriginalFilename(multipartFile.getOriginalFilename());
        file.setStatus(FileStatus.NEW);
        File save = fileRepository.save(file);
        return new FileIdResponse(save.getId());
    }

    @Override
    public List<FileResponse> getAllFiles() {
        List<File> files;
        files = fileRepository.findAll();
        return files.stream()
                .map(this::mapToResponseFile)
                .toList();
    }

    @Override
    @Transactional
    public void processFile(long id) {
        File file = fileRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException(id));
        if (!Files.exists(Paths.get(file.getStoragePath()))) {
            throw new FileNotFoundException(id);
        }
        if (file.getStatus() != FileStatus.NEW) {
            throw new InvalidFileStatusException(id, file.getStatus().toString());
        }
        file.setStatus(FileStatus.IN_PROGRESS);
        fileRepository.save(file);

        fileProcessingService.processFileAsync(file.getId(), file.getStoragePath());
    }

    @Override
    public DetailedFileStatistic getDetailedFileStatistic(long id) {
        File file = fileRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException(id));

        List<ProcessingError> errors = fileErrorRepository.findByFileId(id).stream()
                .map(FileError::getProcessingError)
                .toList();

        return new DetailedFileStatistic(file.getFileStatistic(), errors);
    }

    @Override
    public List<ClientResponse> getAllUsers() {
        List<User> users;
        users = userRepository.findAll();
        return users.stream()
                .map(this::mapToUserResponse)
                .toList();
    }

    private FileResponse mapToResponseFile(File file) {
        return new FileResponse(
                file.getId(),
                file.getStatus(),
                file.getFileStatistic()
        );
    }

    private ClientResponse mapToUserResponse(User user) {
        return new ClientResponse(
                user.getPhone(),
                user.getFirstName(),
                user.getLastName(),
                user.getMiddleName(),
                user.getEmail(),
                user.getBirthDate().toString(),
                user.getCreatedAt().toString(),
                user.getUpdatedAt().toString()
        );
    }
}
