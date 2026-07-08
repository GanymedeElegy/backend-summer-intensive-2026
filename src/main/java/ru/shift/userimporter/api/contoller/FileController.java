package ru.shift.userimporter.api.contoller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.shift.userimporter.api.dto.ClientResponse;
import ru.shift.userimporter.api.dto.DetailedFileStatistic;
import ru.shift.userimporter.api.dto.FileIdResponse;
import ru.shift.userimporter.api.dto.FileResponse;
import ru.shift.userimporter.core.service.FileService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class FileController {

    private final FileService fileService;

    @PostMapping("/files")
    public ResponseEntity<FileIdResponse> createFile(
            @RequestParam("file") MultipartFile file) {
        FileIdResponse createdFile = fileService.uploadAndGetId(file);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdFile);
    }

    @GetMapping("/files/statistics")
    public ResponseEntity<List<FileResponse>> getAllFiles() {
        List<FileResponse> files = fileService.getAllFiles();
        return ResponseEntity.ok(files);
    }

    @PostMapping("/files/{fileId}/processing")
    public ResponseEntity<Void> processFile(
            @PathVariable long fileId) {
        fileService.processFile(fileId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/files/{fileId}/statistics")
    public ResponseEntity<DetailedFileStatistic> getDetailedFileStatistic(
            @PathVariable long fileId) {
        return ResponseEntity.ok(fileService.getDetailedFileStatistic(fileId));
    }

    @GetMapping("/clients")
    public ResponseEntity<List<ClientResponse>> getAllUsers() {
        List<ClientResponse> users = fileService.getAllUsers();
        return ResponseEntity.ok(users);
    }
}
