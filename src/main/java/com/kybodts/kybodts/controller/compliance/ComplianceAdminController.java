package com.kybodts.kybodts.controller.compliance;

import com.kybodts.kybodts.dto.compliance.CommentRequestDto;
import com.kybodts.kybodts.dto.compliance.CommentResponseDto;
import com.kybodts.kybodts.dto.compliance.ComplianceDetailHeaderGetResponseDto;
import com.kybodts.kybodts.dto.compliance.ComplianceDetailResponseDto;
import com.kybodts.kybodts.dto.compliance.ComplianceSummaryResponseDto;
import com.kybodts.kybodts.dto.compliance.SaveCommentResponseDto;
import com.kybodts.kybodts.dto.compliance.admin.ChangeGetResponseDto;
import com.kybodts.kybodts.dto.compliance.admin.ChangePostRequestDto;
import com.kybodts.kybodts.dto.compliance.admin.ChangePostResponseDto;
import com.kybodts.kybodts.dto.compliance.admin.ComplianceDetailHeaderPutRequestDto;
import com.kybodts.kybodts.dto.compliance.admin.ComplianceDetailHeaderPutResponseDto;
import com.kybodts.kybodts.dto.compliance.detailContent.ComplianceDetailContentRequestDto;
import com.kybodts.kybodts.dto.compliance.detailContent.ComplianceDetailContentResponseDto;
import com.kybodts.kybodts.dto.standard.PageDto;
import com.kybodts.kybodts.dto.standard.PageResponseDto;
import com.kybodts.kybodts.dto.standard.ResponseDto;
import com.kybodts.kybodts.service.compliance.ComplianceAdminService;
import com.kybodts.kybodts.service.compliance.ComplianceDetailContentService;
import com.kybodts.kybodts.service.mail.ComplianceMailService;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/admin/compliances")
@RequiredArgsConstructor
public class ComplianceAdminController {

    private final ComplianceAdminService complianceAdminService;
    private final ComplianceDetailContentService complianceDetailContentService;
    private final ComplianceMailService complianceMailService;

    @GetMapping("{templateId}/{complianceId}/detail/header")
    public ResponseEntity<ResponseDto<ComplianceDetailHeaderGetResponseDto>> getComplianceDetailHeader(
            @PathVariable("templateId") Integer templateId,
            @PathVariable("complianceId") Long complianceId
    ) {

        ComplianceDetailHeaderGetResponseDto response = complianceAdminService.getComplianceDetailHeader(templateId,
                complianceId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ResponseDto.success(HttpStatus.OK, "컴플라이언스 요청 조회", response));
    }

    @PutMapping("{templateId}/{complianceId}/detail/header")
    public ResponseEntity<ResponseDto<ComplianceDetailHeaderPutResponseDto>> putComplianceDetailHeader(
            @PathVariable("templateId") Integer templateId,
            @PathVariable("complianceId") Long complianceId,
            @RequestBody ComplianceDetailHeaderPutRequestDto requestDto
    ) {

        ComplianceDetailHeaderPutResponseDto response = complianceAdminService.putComplianceDetailHeader(templateId,
                complianceId, requestDto);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ResponseDto.success(HttpStatus.OK, "컴플라이언스 요청 수정", response));
    }

    @GetMapping("")
    public ResponseEntity<PageResponseDto<List<ComplianceSummaryResponseDto>>> getFilteredCompliances(
            @RequestParam(name = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(name = "dateRange", defaultValue = "lastModifiedAt")
            @Schema(allowableValues = {"lastModifiedAt", "startAt", "endAt"}) String dateRange,
            @RequestParam(name = "template", defaultValue = "all")
            @Schema(allowableValues = {"all", "ISO27001", "ISMS-P"}) String template,
            @RequestParam(name = "status", defaultValue = "all") String status,
            @RequestParam(name = "range", defaultValue = "all")
            @Schema(allowableValues = {"all", "client", "generalManager"}) String range,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "offset", defaultValue = "10") int offset
    ) {
        Page<ComplianceSummaryResponseDto> complianceList = complianceAdminService.getFilteredCompliance(
                startDate, endDate, dateRange, template, status, range, keyword, page, offset);

        PageDto pagination = PageDto.from(complianceList);

        // 데이터 없을 때 반환값
        if (pagination.getTotalItems() == 0) {
            return ResponseEntity.ok()
                    .build();
        }

        return ResponseEntity.ok(PageResponseDto.success(pagination, complianceList.getContent()));
    }

    @GetMapping("{templateId}/{complianceId}/detail/comments")
    public ResponseEntity<PageResponseDto<List<CommentResponseDto>>> getComments(
            @PathVariable Long complianceId,
            @PathVariable Integer templateId,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "offset", defaultValue = "10") int offset
    ) {
        Page<CommentResponseDto> commentList = complianceAdminService.getComments(
                complianceId, templateId, page, offset);

        PageDto pagination = PageDto.from(commentList);

        // 데이터 없을 때 반환값
        if (pagination.getTotalItems() == 0) {
            return ResponseEntity.ok()
                    .build();
        }

        return ResponseEntity.ok(PageResponseDto.success(pagination, commentList.getContent()));
    }

    // 컴플라이언스 변경사항 조회
    @GetMapping("{templateId}/{complianceId}/detail/changes")
    public ResponseEntity<PageResponseDto<List<ChangeGetResponseDto>>> getComplianceChanges(
            @PathVariable(name = "templateId") Integer templateId,
            @PathVariable(name = "complianceId") Long complianceId,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "offset", defaultValue = "10") int offset
    ) {

        PageResponseDto<List<ChangeGetResponseDto>> changePage = complianceAdminService.getComplianceChange(
                templateId, complianceId, page, offset);

        return ResponseEntity.status(HttpStatus.OK)
                .body(PageResponseDto.success(changePage.getPagination(), changePage.getData()));
    }

    // 컴플라이언스 변경사항 등록
    @PostMapping("{templateId}/{complianceId}/detail/changes")
    public ResponseEntity<ResponseDto<ChangePostResponseDto>> postComplianceChanges(
            @PathVariable(name = "templateId") Integer templateId,
            @PathVariable(name = "complianceId") Long complianceId,
            @RequestBody ChangePostRequestDto comment
    ) {

        ChangePostResponseDto responseDto = complianceAdminService.postComplianceChanges(templateId, complianceId,
                comment);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ResponseDto.success(HttpStatus.OK, "변경사항 등록 완료", responseDto));
    }

    // 코멘트 등록
    @PostMapping("{templateId}/{complianceId}/detail/comments")
    public ResponseEntity<ResponseDto<SaveCommentResponseDto>> postComment(
            @PathVariable Integer templateId,
            @PathVariable Long complianceId,
            @RequestBody CommentRequestDto comment
    ) {
        SaveCommentResponseDto responseDto = complianceAdminService.saveComment(templateId, complianceId, comment);

        return ResponseEntity.ok(ResponseDto.success(HttpStatus.OK,
                "저장되었습니다",
                responseDto));
    }

    //상세보기 조회
    @GetMapping("{templateId}/{complianceId}/detail/{areaId}")
    public ResponseEntity<ResponseDto<ComplianceDetailResponseDto>> getDetails(@PathVariable Integer templateId,
            @PathVariable Long complianceId, @PathVariable Integer areaId) {
        ComplianceDetailResponseDto response = complianceDetailContentService.getAdminComplianceDetail(templateId,
                complianceId, areaId);
        return ResponseEntity.ok(ResponseDto.success(HttpStatus.OK, "분야 조회 성공", response));
    }


    // 컴플라이언스 변경
    @PutMapping("{templateId}/{complianceId}/detail/{areaId}")
    public ResponseEntity<ResponseDto<ComplianceDetailContentResponseDto>> putCompliance(
            @PathVariable Integer templateId,
            @PathVariable Long complianceId,
            @PathVariable Integer areaId,
            @RequestBody ComplianceDetailContentRequestDto request
    ) {
        ComplianceDetailContentResponseDto responseDto = complianceAdminService.saveCompliance(templateId, complianceId,
                areaId, request);

        return ResponseEntity.ok(ResponseDto.success(HttpStatus.OK,
                "저장되었습니다.",
                responseDto));
    }

}
