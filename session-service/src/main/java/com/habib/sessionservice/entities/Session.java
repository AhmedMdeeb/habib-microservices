package com.habib.sessionservice.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "sessions")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The id belongs to the Child Service. No foreign key: that table is in another database.
    @Column(nullable = false)
    private Long childId;

    // Empty for a home session.
    @Column(length = 20)
    private String therapistCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(12)")
    private SessionMode mode;

    @Column(nullable = false, columnDefinition = "datetime")
    private LocalDateTime startedAt;

    // Empty while the session is open.
    @Column(columnDefinition = "datetime")
    private LocalDateTime endedAt;
}
