package com.kybodts.kybodts.dto.compliance;

import com.kybodts.kybodts.entity.compliance.ComplianceAttachment;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AttachmentDto {

    Long fileId;
    String fileName;
    Long fileSize;

    public static AttachmentDto from(ComplianceAttachment file) {
        return new AttachmentDto(
                file.getId(),
                file.getFileName(),
                file.getFileSize()
        );
    }
}
