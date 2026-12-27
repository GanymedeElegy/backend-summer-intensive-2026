package ru.shift.userimporter.api.dto;

import ru.shift.userimporter.core.model.file.FileStatistic;
import ru.shift.userimporter.core.model.file.FileStatus;

public record FileResponse(
        long id,
        FileStatus status,
        FileStatistic statistic
) {
}
