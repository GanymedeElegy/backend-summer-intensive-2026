package ru.shift.userimporter.core.model.error;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProcessingError {
    @Column(name = "row_number", nullable = false)
    private int rowNumber;
    @Column(name = "error_code", nullable = false)
    @Enumerated(EnumType.STRING)
    private ErrorCode errorCode;
    @Column(name = "error_message", nullable = false)
    private String errorMessage;
}
