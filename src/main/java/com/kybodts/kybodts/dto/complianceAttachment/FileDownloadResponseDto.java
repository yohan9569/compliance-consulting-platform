package com.kybodts.kybodts.dto.complianceAttachment;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.core.io.Resource;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FileDownloadResponseDto {

    Resource resource;
    String originalName;

    public static FileDownloadResponseDto from(Resource resource, String originalName) {

        return new FileDownloadResponseDto(resource, originalName);
    }

}
