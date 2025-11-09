package com.kybodts.kybodts.dto.complianceAttachment;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AttachmentInfoDto {

    String originalName;
    String extension;
    long fileSize;

    public static AttachmentInfoDto from(MultipartFile file) {
        String originalName = file.getOriginalFilename();
        String extension = StringUtils.getFilenameExtension(originalName);
        long fileSize = file.getSize();
        return new AttachmentInfoDto(originalName, extension, fileSize);
    }
}
