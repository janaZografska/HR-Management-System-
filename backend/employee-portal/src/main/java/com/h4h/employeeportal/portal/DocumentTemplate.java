package com.h4h.employeeportal.portal;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "portal_template")
@Getter
@Setter
@NoArgsConstructor
public class DocumentTemplate {
    @Id
    private UUID id = UUID.randomUUID();

    private String name;

    @Column(columnDefinition = "text")
    private String content;
}
