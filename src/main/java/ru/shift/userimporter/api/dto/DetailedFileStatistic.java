package ru.shift.userimporter.api.dto;

import ru.shift.userimporter.core.model.file.FileStatistic;
import ru.shift.userimporter.core.model.error.ProcessingError;

import java.util.List;

public record DetailedFileStatistic(
        FileStatistic fileStatistic,
        List<ProcessingError> processingError
) {
}
