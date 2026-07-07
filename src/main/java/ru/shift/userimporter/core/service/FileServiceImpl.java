package ru.shift.userimporter.core.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.shift.userimporter.api.dto.FileIdResponse;
import ru.shift.userimporter.api.dto.FileResponse;
import ru.shift.userimporter.core.model.File;
import ru.shift.userimporter.core.model.FileStatus;
import ru.shift.userimporter.core.repository.FileRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final FileRepository fileRepository;
    private final FileStorageService fileStorageService;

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

    private FileResponse mapToResponseFile(File file) {
        return new FileResponse(
                file.getId(),
                file.getStatus(),
                file.getFileStatistic()
        );
    }
}
