package ru.shift.userimporter.core.model.error;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "file_processing_errors")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FileError {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(name = "file_id", nullable = false)
    private long fileId;
    @Embedded
    private ProcessingError processingError = new ProcessingError();
    @Column(name = "raw_data")
    private String rawData;
}
