package ru.shift.userimporter.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.shift.userimporter.core.model.error.FileError;

public interface FileErrorRepository extends JpaRepository<FileError, Long> {
}
