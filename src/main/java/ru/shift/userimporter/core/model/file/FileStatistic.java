package ru.shift.userimporter.core.model.file;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FileStatistic {
    @Column(name = "inserted_rows", nullable = false)
    private int insertedRows;
    @Column(name = "updated_rows", nullable = false)
    private int updatedRows;
    @Column(name = "error_processed_lines_count", nullable = false)
    private int errCount;
}
