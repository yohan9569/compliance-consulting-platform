package com.kybodts.kybodts.controller.compliance;

import com.kybodts.kybodts.dto.compliance.ComplianceApplyRequestDto;
import com.kybodts.kybodts.dto.compliance.ComplianceDetailHeaderGetResponseDto;
import com.kybodts.kybodts.dto.compliance.ComplianceDetailResponseDto;
import com.kybodts.kybodts.dto.compliance.InProgressResponseDto;
import com.kybodts.kybodts.dto.compliance.TemplateTreeResponseDto;
import com.kybodts.kybodts.dto.complianceAttachment.FileDownloadResponseDto;
import com.kybodts.kybodts.dto.standard.ResponseDto;
import com.kybodts.kybodts.service.compliance.ComplianceClientService;
import com.kybodts.kybodts.service.compliance.ComplianceDetailContentService;
import com.kybodts.kybodts.service.compliance.ComplianceResponseAttachmentService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequestMapping("/client/compliances")
@RestController
public class ComplianceClientController {

    ComplianceClientService complianceClientService;
    ComplianceDetailContentService complianceDetailContentService;
    ComplianceResponseAttachmentService complianceResponseAttachmentService;

    // 사용자 컴플라이언스 인증영역 상세 - 헤더영역
    @GetMapping("/{templateId}/{complianceId}/detail/header")
    public ResponseEntity<ResponseDto<ComplianceDetailHeaderGetResponseDto>> getAuthenticationDetailHeader(
            @PathVariable Integer templateId,
            @PathVariable Long complianceId
    ) {

        ComplianceDetailHeaderGetResponseDto responseDto = complianceClientService.getComplianceDetailHeader(
                templateId,
                complianceId
        );

        return ResponseEntity.ok(ResponseDto.success(HttpStatus.OK, "컴플라이언스 요청 조회", responseDto));
    }


    // 진행 중인 컴플라이언스 내역 조회
    @GetMapping("")
    public ResponseEntity<ResponseDto<List<InProgressResponseDto>>> getComplianceInProgress() {
        List<InProgressResponseDto> content = complianceClientService.getComplianceInProgress();

        // 데이터 없을 때 반환값
        if (content.isEmpty()) {
            return ResponseEntity.ok()
                    .build();
        }

        return ResponseEntity.ok(ResponseDto.success(HttpStatus.OK, "조회 성공", content));
    }

    @PostMapping("/{templateId}/apply")
    public ResponseEntity<ResponseDto<String>> applyCompliance(@PathVariable(name = "templateId") Integer templateId) {
        ComplianceApplyRequestDto dto = new ComplianceApplyRequestDto(templateId, null);
        complianceClientService.applyCompliance(dto);
        return ResponseEntity.ok(ResponseDto.success(HttpStatus.OK, "신청 끝"));
    }

    @GetMapping("request/{templateId}")
    public ResponseEntity<ResponseDto<TemplateTreeResponseDto>> getUserComplianceCertification(
            @PathVariable Integer templateId
    ) {

        TemplateTreeResponseDto responseDto = complianceDetailContentService.getComplianceCertification(templateId);

        return ResponseEntity.ok(ResponseDto.success(HttpStatus.OK, "조회 성공",
                responseDto));
    }

    //상세보기 조회
    @GetMapping("{templateId}/{complianceId}/detail/{areaId}")
    public ResponseEntity<ResponseDto<ComplianceDetailResponseDto>> getDetails(@PathVariable Integer templateId,
            @PathVariable Long complianceId, @PathVariable Integer areaId) {
        ComplianceDetailResponseDto response = complianceDetailContentService.getClientComplianceDetail(templateId,
                complianceId, areaId);
        return ResponseEntity.ok(ResponseDto.success(HttpStatus.OK, "분야 조회 성공", response));
    }

    @GetMapping("/{templateId}/{complianceId}/detail/file/{fileId}")
    public ResponseEntity<Resource> getDownloadFile(@PathVariable Integer templateId,
            @PathVariable Long complianceId, @PathVariable Long fileId) {
        FileDownloadResponseDto responseDto = complianceResponseAttachmentService.downloadFile(templateId,
                complianceId,
                fileId);
        Resource urlResource = responseDto.getResource();
        String fileName = responseDto.getOriginalName();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(fileName, StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .body(urlResource);
    }

}
