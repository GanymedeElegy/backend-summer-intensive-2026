package ru.shift.userimporter.api.dto;

import ru.shift.userimporter.core.model.FileStatistic;
import ru.shift.userimporter.core.model.FileStatus;

public record FileResponse(
        long id,
        FileStatus status,
        FileStatistic statistic
) {
}
