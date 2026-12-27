package ru.shift.userimporter.core.util;

import org.springframework.stereotype.Component;
import ru.shift.userimporter.core.model.error.ErrorCode;
import ru.shift.userimporter.core.model.error.ProcessingError;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class FileValidator {

    private static final int EXPECTED_FIELDS_COUNT = 6;
    private static final int MIN_AGE = 18;
    private static final Pattern NAME_PATTERN = Pattern.compile("^[А-ЯЁ][а-яёА-ЯЁ'\\- ]{2,49}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@(shift\\.com|shift\\.ru)$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^7\\d{10}$");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public List<ProcessingError> validate(String[] fields, int rowNumber) {
        List<ProcessingError> errors = new ArrayList<>();
        if (fields.length != EXPECTED_FIELDS_COUNT) {
            errors.add(error(rowNumber, ErrorCode.INVALID_FORMAT,
                    "Expected " + EXPECTED_FIELDS_COUNT + " fields, fef: " + fields.length));
            return errors;
        }

        String firstName = fields[0].trim();
        String lastName = fields[1].trim();
        String middleName = fields[2].trim();
        String email = fields[3].trim();
        String phone = fields[4].trim();
        String birthDateLine = fields[5].trim();

        if (!NAME_PATTERN.matcher(firstName).matches()) {
            errors.add(error(rowNumber, ErrorCode.INVALID_NAME,
                    "Invalid first name format (3-50 Cyrillic characters, starts with capital)"));
        }

        if (!NAME_PATTERN.matcher(lastName).matches()) {
            errors.add(error(rowNumber, ErrorCode.INVALID_LAST_NAME,
                    "Invalid last name format (3-50 Cyrillic characters, starts with capital)"));
        }

        if (!middleName.trim().isEmpty() && !NAME_PATTERN.matcher(middleName).matches()) {
            errors.add(error(rowNumber, ErrorCode.INVALID_MIDDLE_NAME,
                    "Invalid middle name format (3-50 Cyrillic characters, starts with capital)"));
        }

        if (email.length() > 100 || !EMAIL_PATTERN.matcher(email).matches()) {
            errors.add(error(rowNumber, ErrorCode.INVALID_EMAIL,
                    "Invalid email. Must end with @shift.com or @shift.ru"));
        }

        if (!PHONE_PATTERN.matcher(phone).matches()) {
            errors.add(error(rowNumber, ErrorCode.INVALID_PHONE,
                    "Invalid phone number. Must be 11 digits starting with 7"));
        }

        try {
            LocalDate birthDate = LocalDate.parse(birthDateLine, DATE_FORMAT);
            if (Period.between(birthDate, LocalDate.now()).getYears() < MIN_AGE) {
                errors.add(error(rowNumber, ErrorCode.INVALID_BIRTHDATE,
                        "Invalid date of birth. Must be at least 18 years old"));
            }
        } catch (DateTimeParseException e) {
            errors.add(error(rowNumber, ErrorCode.INVALID_BIRTHDATE,
                    "Invalid date of birth. Required format yyyy-MM-dd"));
        }
        return errors;
    }

    private ProcessingError error(int rowNumber, ErrorCode code, String message) {
        return new ProcessingError(rowNumber, code, message);
    }
}
