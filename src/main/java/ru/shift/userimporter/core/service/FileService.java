package ru.shift.userimporter.core.service;

import org.springframework.web.multipart.MultipartFile;
import ru.shift.userimporter.api.dto.ClientResponse;
import ru.shift.userimporter.api.dto.DetailedFileStatistic;
import ru.shift.userimporter.api.dto.FileIdResponse;
import ru.shift.userimporter.api.dto.FileResponse;

import java.util.List;

public interface FileService {
    FileIdResponse uploadAndGetId(MultipartFile file);

    List<FileResponse> getAllFiles();

    void processFile(long id);

    DetailedFileStatistic getDetailedFileStatistic(long id);

    List<ClientResponse> getAllUsers();
}
