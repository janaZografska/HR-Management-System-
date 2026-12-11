package com.h4h.employeeportal.portal;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "portal_photo")
@Getter
@Setter
@NoArgsConstructor
public class ProfilePhoto {
    @Id
    private UUID employeeUuid;

    private String contentType;

    @Column(columnDefinition = "bytea")
    private byte[] data;
}
