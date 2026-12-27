package ru.shift.userimporter.api.dto;

public record ClientResponse(
        String phone,
        String name,
        String lastName,
        String middleName,
        String email,
        String birthDate,
        String creationTime,
        String updateTime
) {
}
