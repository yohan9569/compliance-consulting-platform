package com.kybodts.kybodts.dto.complianceAttachment;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class FilesPostResponseDto {

    Long fileId;

    public static FilesPostResponseDto from(Long fileId) {
        return new FilesPostResponseDto(fileId);

    }

}
