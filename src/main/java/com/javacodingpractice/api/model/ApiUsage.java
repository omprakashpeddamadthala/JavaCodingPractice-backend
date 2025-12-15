package com.javacodingpractice.api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "api_usage")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ApiUsage extends BaseEntity {

    @Column(unique = true)
    private String identifier; // IP address for anonymous, User ID (string) for authenticated

    private int usageCount;

    private LocalDateTime lastUsedAt; // Kept since it is specific logic, separate from updatedAt
}
