package com.kybodts.kybodts.dto.complianceAttachment;

import java.nio.file.Path;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AttachmentMetaDataDto {

    String originalName;
    String nameInDirectory;
    Path filePath;
    Long fileSize;
    String fileType;
    Long responseId;
    Long userId;

    public static AttachmentMetaDataDto from(String originalName, String nameInDirectory, Path filePath, Long fileSize,
            String fileType,
            Long responseId,
            Long userId) {
        return new AttachmentMetaDataDto(originalName, nameInDirectory, filePath, fileSize, fileType, responseId,
                userId);
    }

}

