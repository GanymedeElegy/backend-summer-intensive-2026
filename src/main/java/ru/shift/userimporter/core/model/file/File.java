package ru.shift.userimporter.core.model.file;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "uploaded_files")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class File {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(name = "original_filename", nullable = false)
    @NotBlank
    private String originalFilename;
    @Column(name = "storage_path", nullable = false)
    @NotBlank
    private String storagePath;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private FileStatus status;
    @Embedded
    private FileStatistic fileStatistic = new FileStatistic();
}
