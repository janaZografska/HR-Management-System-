package com.h4h.employeeportal.portal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/portal/employees/{id}/photo")
@RequiredArgsConstructor
@Transactional
public class PhotoController {
    private final PhotoRepository photos;
    private final AccessService access;
    private final ActivityService activity;

    public record PhotoInput(
            @NotNull @Pattern(regexp = "image/png|image/jpeg")
            String contentType,

            @NotNull @Size(min = 8, max = 2097152) byte[] data) {}

    @GetMapping
    public ResponseEntity<byte[]> get(@PathVariable UUID id) {
        access.requireOwnerOrHr(id);
        return photos.findById(id)
                .map(p -> ResponseEntity.ok()
                        .header(HttpHeaders.CACHE_CONTROL, "no-store")
                        .contentType(MediaType.parseMediaType(p.getContentType()))
                        .body(p.getData()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping
    public void save(@PathVariable UUID id, @Valid @RequestBody PhotoInput input) {
        access.requireOwnerOrHr(id);
        var bytes = input.data();
        boolean png = bytes[0] == (byte) 137
                && bytes[1] == 80
                && bytes[2] == 78
                && bytes[3] == 71
                && bytes[4] == 13
                && bytes[5] == 10
                && bytes[6] == 26
                && bytes[7] == 10;
        boolean jpeg = bytes[0] == (byte) 255 && bytes[1] == (byte) 216 && bytes[2] == (byte) 255;
        if (!(input.contentType().equals("image/png") ? png : jpeg))
            throw new IllegalArgumentException("Choose a valid PNG or JPEG image.");
        var p = new ProfilePhoto();
        p.setEmployeeUuid(id);
        p.setContentType(input.contentType());
        p.setData(bytes);
        photos.save(p);
        activity.record("PROFILE_PHOTO_UPDATED", id, "Profile photo updated.");
    }

    @DeleteMapping
    public void remove(@PathVariable UUID id) {
        access.requireOwnerOrHr(id);
        photos.deleteById(id);
        activity.record("PROFILE_PHOTO_REMOVED", id, "Profile photo removed.");
    }
}
