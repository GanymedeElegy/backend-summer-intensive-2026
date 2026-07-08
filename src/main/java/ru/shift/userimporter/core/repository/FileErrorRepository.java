package ru.shift.userimporter.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.shift.userimporter.core.model.error.FileError;

import java.util.List;

public interface FileErrorRepository extends JpaRepository<FileError, Long> {
    List<FileError> findByFileId(long fileId);
}
