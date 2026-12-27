package ru.shift.userimporter.core.model.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.sql.Timestamp;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name = "first_name", nullable = false, length = 50)
    @NotBlank
    private String firstName;
    @Column(name = "last_name", nullable = false, length = 50)
    @NotBlank
    private String lastName;
    @Column(name = "middle_name", length = 50)
    private String middleName;
    @Column(name = "email", nullable = false, unique = true, length = 100)
    @NotBlank
    @Size(max = 100)
    private String email;
    @Column(name = "phone", nullable = false, unique = true, length = 11)
    @NotBlank
    private String phone;
    @Column(name = "birth_date", nullable = false)
    @NotNull
    private LocalDate birthDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    @CreatedDate
    private Timestamp createdAt;
    @Column(name = "updated_at", nullable = false)
    @LastModifiedDate
    private Timestamp updatedAt;
}
