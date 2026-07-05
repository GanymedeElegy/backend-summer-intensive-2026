package ru.shift.userimporter.core.service;

import org.springframework.web.multipart.MultipartFile;
import ru.shift.userimporter.api.dto.FileIdResponse;

public interface FileService {
    FileIdResponse uploadAndGetId(MultipartFile file);
}
