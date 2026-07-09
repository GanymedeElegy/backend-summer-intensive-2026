package ru.shift.userimporter;

import org.junit.jupiter.api.Test;
import ru.shift.userimporter.core.model.error.ErrorCode;
import ru.shift.userimporter.core.model.error.ProcessingError;
import ru.shift.userimporter.core.util.FileValidator;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FileValidatorTest {

    private final FileValidator validator = new FileValidator();

    @Test
    void validRow_hasNoErrors() {
        String[] fields = {"Джон", "Доо", "Дональдович", "john.doe@shift.com", "79161234567", "1990-05-15"};
        assertThat(validator.validate(fields, 1)).isEmpty();
    }

    @Test
    void validRow_withoutMiddleName_hasNoErrors() {
        String[] fields = {"Джон", "Доо", "", "john.doe@shift.com", "79135553535", "2000-01-01"};
        assertThat(validator.validate(fields, 1)).isEmpty();
    }

    @Test
    void wrongFieldsCount_returnsInvalidFormat() {
        String[] fields = {"Джон", "Доо"};
        List<ProcessingError> errors = validator.validate(fields, 1);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0).getErrorCode()).isEqualTo(ErrorCode.INVALID_FORMAT);
    }

    @Test
    void invalidFirstName_returnsInvalidName() {
        String[] fields = {"John", "Доо", "Дональдович", "john.doe@shift.com", "79135553535", "2000-01-01"};
        assertThat(validator.validate(fields, 1))
                .extracting(ProcessingError::getErrorCode)
                .contains(ErrorCode.INVALID_NAME);
    }

    @Test
    void invalidEmailDomain_returnsInvalidEmail() {
        String[] fields = {"Джон", "Доо", "Дональдович", "john.doe@gmail.com", "79135553535", "2000-01-01"};
        assertThat(validator.validate(fields, 1))
                .extracting(ProcessingError::getErrorCode)
                .contains(ErrorCode.INVALID_EMAIL);
    }

    @Test
    void invalidPhone_returnsInvalidPhone() {
        String[] fields = {"Джон", "Доо", "Дональдович", "john.doe@shift.com", "89135553535", "2000-01-01"};
        assertThat(validator.validate(fields, 1))
                .extracting(ProcessingError::getErrorCode)
                .contains(ErrorCode.INVALID_PHONE);
    }

    @Test
    void underageBirthDate_returnsInvalidBirthdate() {
        String[] fields = {"Джон", "Доо", "Дональдович", "john.doe@shift.com", "79135553535", "2020-01-01"};
        assertThat(validator.validate(fields, 1))
                .extracting(ProcessingError::getErrorCode)
                .contains(ErrorCode.INVALID_BIRTHDATE);
    }

    @Test
    void malformedBirthDate_returnsInvalidBirthdate() {
        String[] fields = {"Джон", "Доо", "Дональдович", "john.doe@shift.com", "79135553535", "01-01-2000"};
        assertThat(validator.validate(fields, 1))
                .extracting(ProcessingError::getErrorCode)
                .contains(ErrorCode.INVALID_BIRTHDATE);
    }
}