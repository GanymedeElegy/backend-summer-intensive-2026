package ru.shift.userimporter.api.contoller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.shift.userimporter.api.dto.ClientResponse;
import ru.shift.userimporter.core.service.FileService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/clients")
public class UserController {

    private final FileService fileService;

    @GetMapping
    public ResponseEntity<List<ClientResponse>> getAllUsers() {
        List<ClientResponse> users = fileService.getAllUsers();
        return ResponseEntity.ok(users);
    }
}
