package ru.shift.userimporter.api.contoller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.shift.userimporter.api.dto.FileIdResponse;
import ru.shift.userimporter.core.service.FileService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/files")
public class FileController {

    private final FileService fileService;

    @PostMapping
    public ResponseEntity<FileIdResponse> createFile(
            @RequestParam("file") MultipartFile file) {
        FileIdResponse createdFile = fileService.uploadAndGetId(file);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdFile);
    }
}
