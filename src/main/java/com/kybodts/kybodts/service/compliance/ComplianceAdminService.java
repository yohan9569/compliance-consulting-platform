package com.kybodts.kybodts.service.compliance;

import com.kybodts.kybodts.common.utils.ParseDateTime;
import com.kybodts.kybodts.dto.compliance.CommentRequestDto;
import com.kybodts.kybodts.dto.compliance.CommentResponseDto;
import com.kybodts.kybodts.dto.compliance.ComplianceDetailHeaderGetResponseDto;
import com.kybodts.kybodts.dto.compliance.ComplianceSummaryDto;
import com.kybodts.kybodts.dto.compliance.ComplianceSummaryResponseDto;
import com.kybodts.kybodts.dto.compliance.FirstLevelDto;
import com.kybodts.kybodts.dto.compliance.SaveCommentResponseDto;
import com.kybodts.kybodts.dto.compliance.TaskCountDto;
import com.kybodts.kybodts.dto.compliance.admin.ChangeGetResponseDto;
import com.kybodts.kybodts.dto.compliance.admin.ChangePostRequestDto;
import com.kybodts.kybodts.dto.compliance.admin.ChangePostResponseDto;
import com.kybodts.kybodts.dto.compliance.admin.ComplianceDetailHeaderPutRequestDto;
import com.kybodts.kybodts.dto.compliance.admin.ComplianceDetailHeaderPutResponseDto;
import com.kybodts.kybodts.dto.compliance.detailContent.ComplianceDetailContentRequestDto;
import com.kybodts.kybodts.dto.compliance.detailContent.ComplianceDetailContentResponseDto;
import com.kybodts.kybodts.dto.compliance.detailContent.ControlItemsDto;
import com.kybodts.kybodts.dto.compliance.detailContent.DetailsDto;
import com.kybodts.kybodts.dto.compliance.detailContent.TaskManagerDto;
import com.kybodts.kybodts.dto.standard.PageDto;
import com.kybodts.kybodts.dto.standard.PageResponseDto;
import com.kybodts.kybodts.entity.User;
import com.kybodts.kybodts.entity.compliance.AssignWork;
import com.kybodts.kybodts.entity.compliance.AssignmentNodeRegistry;
import com.kybodts.kybodts.entity.compliance.Change;
import com.kybodts.kybodts.entity.compliance.Comment;
import com.kybodts.kybodts.entity.compliance.ComplianceRequest;
import com.kybodts.kybodts.entity.compliance.ComplianceRequestStatus;
import com.kybodts.kybodts.entity.compliance.ComplianceResponse;
import com.kybodts.kybodts.entity.compliance.ComplianceResponseAnswer;
import com.kybodts.kybodts.entity.compliance.ManagerAssignment;
import com.kybodts.kybodts.entity.compliance.ResponseNodeRegistry;
import com.kybodts.kybodts.exception.CustomException;
import com.kybodts.kybodts.exception.ErrorCode;
import com.kybodts.kybodts.mapper.ComplianceMapper;
import com.kybodts.kybodts.repository.AssignWorkRepository;
import com.kybodts.kybodts.repository.AssignmentNodeRegistryRepository;
import com.kybodts.kybodts.repository.ChangeRepository;
import com.kybodts.kybodts.repository.CommentRepository;
import com.kybodts.kybodts.repository.ComplianceRequestRepository;
import com.kybodts.kybodts.repository.ComplianceResponseRepository;
import com.kybodts.kybodts.repository.ManagerAssignmentRepository;
import com.kybodts.kybodts.repository.ResponseNodeRegistryRepository;
import com.kybodts.kybodts.repository.UserRepository;
import com.kybodts.kybodts.repository.compliance.template.IsmsPSecondLevelRepository;
import com.kybodts.kybodts.repository.compliance.template.Iso27001SecondLevelRepository;
import com.kybodts.kybodts.service.compliance.templateBuilder.TemplateBuilderInterface;
import com.kybodts.kybodts.service.compliance.templateBuilder.TemplateStrategyProvider;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class ComplianceAdminService {

    ComplianceRequestRepository complianceRequestRepository;
    ComplianceMapper complianceMapper;
    AssignWorkRepository assignWorkRepository;
    UserRepository userRepository;
    ManagerAssignmentRepository managerAssignmentRepository;
    CommentRepository commentRepository;
    ChangeRepository changeRepository;
    AssignmentNodeRegistryRepository assignmentNodeRegistryRepository;
    ResponseNodeRegistryRepository responseNodeRegistryRepository;
    ComplianceResponseRepository complianceResponseRepository;
    ComplianceValidationHelper validationHelper;
    Iso27001SecondLevelRepository iso27001SecondLevelRepository;
    IsmsPSecondLevelRepository ismsPSecondLevelRepository;
    TemplateStrategyProvider templateStrategyProvider;

    // 관리목록 조회
    @Transactional
    public Page<ComplianceSummaryResponseDto> getFilteredCompliance(LocalDate startDate, LocalDate endDate,
            String dateRange, String template, String status, String range, String keyword, int page, int size) {

        LocalDate actualEndDate = (endDate == null) ? LocalDate.now() : endDate;
        LocalDate actualStartDate = (startDate == null) ? actualEndDate.minusMonths(6) : startDate;

        // 진행 상태를 2개 요청 받은 경우
        List<String> statusList = new ArrayList<>();
        if (status.contains(",")) {
            statusList.addAll(Arrays.asList(status.split(",")));
            status = null;
        }

        // MyBatis 실행
        int actualPage = Math.max(page - 1, 0);
        int offset = actualPage * size;

        List<ComplianceSummaryDto> content = complianceMapper.getFilteredCompliances(
                actualStartDate, actualEndDate, dateRange, template, status, statusList, range, keyword, offset, size
        );

        int total = complianceMapper.countFilteredCompliances(
                actualStartDate, actualEndDate, dateRange, template, status, statusList, range, keyword
        );

        // LinkedHashMap 으로 변환
        LinkedHashMap<Long, ComplianceSummaryDto> contentMap = content.stream()
                .collect(Collectors.toMap(
                        ComplianceSummaryDto::getCompliancesId, // keyMapper
                        item -> item,                           // valueMapper
                        (existing, replacement) -> existing,    // mergeFunction (중복 키 처리)
                        LinkedHashMap::new                      // mapFactory
                ));

        // id 추출
        List<Long> complianceIds = content.stream()
                .map(ComplianceSummaryDto::getCompliancesId)
                .toList();

        // 완료, 미완료된 업무 수를 계산
        List<TaskCountDto> taskCounts = assignWorkRepository.countTaskStatusByComplianceRequestId(complianceIds);

        // Map 으로 변환
        Map<Long, TaskCountDto> taskCountsMap = taskCounts.stream()
                .collect(Collectors.toMap(TaskCountDto::getComplianceId, item -> item));

        // responseDto 생성
        List<ComplianceSummaryResponseDto> responseDto = new ArrayList<>();
        for (Long id : contentMap.keySet()) {
            responseDto.add(ComplianceSummaryResponseDto.from(contentMap.get(id), taskCountsMap.get(id)));
        }

        return new PageImpl<>(responseDto, PageRequest.of(actualPage, size), total);
    }


    // 관리자 상세 헤더 조회
    @Transactional(readOnly = true)
    public ComplianceDetailHeaderGetResponseDto getComplianceDetailHeader(Integer templateId, Long complianceId) {

        // templateId와 complianceId가 일치한지 확인
        validationHelper.validateTemplateRequestMatch(templateId, complianceId);

        // 권한 확인
        validationHelper.checkAdminRole(complianceId);

        // 아이디를 활용하여 요청한 컴플라이언스 객체를 찾아 반환
        ComplianceRequest complianceRequest = complianceRequestRepository.findWithDetailsById(complianceId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        // 업무 완료, 미완료 횟수
        TaskCountDto taskCount = assignWorkRepository.countTaskStatusByComplianceRequestId(
                complianceRequest.getId());

        TemplateBuilderInterface treeBuilder = templateStrategyProvider.getTreeBuilder(templateId);
        List<FirstLevelDto> firstLevelList = treeBuilder.getFirstLevelList(templateId);

        return ComplianceDetailHeaderGetResponseDto.from(
                complianceRequest,
                taskCount,
                firstLevelList
        );
    }

    // 관리자 상세 헤더 수정
    @Transactional
    public ComplianceDetailHeaderPutResponseDto putComplianceDetailHeader(Integer templateId, Long complianceId,
            ComplianceDetailHeaderPutRequestDto requestDto) {

        // templateId와 complianceId가 일치한지 확인
        validationHelper.validateTemplateRequestMatch(templateId, complianceId);

        // 권한 확인
        validationHelper.checkAdminRole(complianceId);

        // 컴플라이언스 요청 객체 가져오기
        ComplianceRequest complianceRequest = complianceRequestRepository.findById(complianceId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        Optional.ofNullable(requestDto.getGeneralManagerId())
                .map(id -> userRepository.findById(id)
                        .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND)))
                .ifPresent(complianceRequest::changeGeneralManager);

        Optional.ofNullable(requestDto.getStartDate())
                .ifPresent(complianceRequest::changeStartAt);

        Optional.ofNullable(requestDto.getEndDate())
                .ifPresent(complianceRequest::changeEndAt);

        complianceRequest.setState();

        complianceRequestRepository.save(complianceRequest);

        return ComplianceDetailHeaderPutResponseDto.from(complianceRequest);
    }


    // 컴플라이언스 변경사항 조회
    public PageResponseDto<List<ChangeGetResponseDto>> getComplianceChange(
            Integer templateId, Long complianceId, Integer page, Integer offset
    ) {
        // 컴플라이언스 요청 존재 여부 확인
        ComplianceRequest complianceRequest = complianceRequestRepository.findById(complianceId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND)); // "해당 컴플라이언스 요청이 존재하지 않습니다."

        // 템플릿-요청 일치 확인 및 권한 검사
        validationHelper.validateTemplateRequestMatch(templateId, complianceId);
        validationHelper.checkAdminRole(complianceId);

        // 페이지 정보 처리 (1부터 시작하는 페이지 번호 보정)
        int requestedPage = Math.max(page, 1);
        int size = offset;
        int pageIndex = requestedPage - 1;

        // 템플릿 이름 조회
        String templateName = complianceRequest.getTemplate()
                .getTemplateName();

        // 변경사항 목록 및 전체 개수 조회 (날짜 기준 내림차순 정렬 포함된 쿼리)
        List<ChangeGetResponseDto> contentList =
                complianceMapper.getFilteredChanges(complianceId, templateName, pageIndex * size, size);
        int total = complianceMapper.countFilteredChanges(complianceId, templateName);

        // 페이지 결과 생성 및 반환
        PageImpl<ChangeGetResponseDto> pageResult =
                new PageImpl<>(contentList, PageRequest.of(pageIndex, size), total);
        PageDto pageDto = PageDto.from(pageResult);

        return PageResponseDto.success(pageDto, contentList);
    }


    // 컴플라이언스 변경사항 등록
    @Transactional
    public ChangePostResponseDto postComplianceChanges(Integer templateId, Long complianceId,
            ChangePostRequestDto requestDto) {
        ComplianceRequest complianceRequest = complianceRequestRepository.findById(complianceId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        // templateId와 complianceId가 일치한지 확인
        validationHelper.validateTemplateRequestMatch(templateId, complianceId);

        // 권한 확인
        validationHelper.checkAdminRole(complianceId);

        // 로그인한 사용자 정보를 가져오는 로직을 추가해야함.
        User user = validationHelper.getUser()
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        Change change = Change.create(requestDto.getComment(), complianceRequest, user);

        changeRepository.save(change);

        ChangePostResponseDto responseDto = ChangePostResponseDto.from(change);

        return responseDto;
    }

    // 코멘트 조회
    @Transactional(readOnly = true)
    public Page<CommentResponseDto> getComments(Long complianceId, Integer templateId, int page, int size) {
        // 템플릿 id 검증
        validationHelper.validateTemplateRequestMatch(templateId, complianceId);

        int actualPage = Math.max(page - 1, 0);
        int offset = actualPage * size;

        List<CommentResponseDto> content = complianceMapper.getFilteredComments(
                complianceId, offset, size
        );

        int total = complianceMapper.countFilteredComments(complianceId);

        return new PageImpl<>(content, PageRequest.of(actualPage, size), total);
    }


    // 코멘트 등록
    @Transactional
    public SaveCommentResponseDto saveComment(Integer templateId, Long complianceId, CommentRequestDto content) {
        // complianceRequest 객체 가져오기
        ComplianceRequest complianceRequest = complianceRequestRepository.findById(complianceId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        // 템플릿 id 검증
        validationHelper.validateTemplateRequestMatch(templateId, complianceId);

        // 로그인한 user 객체 가져오기
        User user = validationHelper.getUser()
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        // comment 객체 생성하기
        Comment comment = Comment.create(content.getComment(), complianceRequest, user);

        return SaveCommentResponseDto.from(commentRepository.save(comment));
    }


    // 컴플라이언스 변경
    @Transactional
    public ComplianceDetailContentResponseDto saveCompliance(Integer templateId, Long complianceId, Integer areaId,
            ComplianceDetailContentRequestDto request) {

        // 템플릿 id 검증
        validationHelper.validateTemplateRequestMatch(templateId, complianceId);

        // 파라미터의 areaId와 request의 area가 같은지 검증
        if (!Objects.equals(areaId, request.getArea())) {
            throw new CustomException(ErrorCode.INVALID_INPUT_VALUE);
        }

        // assignmentNodeRegistryId 조회
        Integer assignmentNodeRegistryId =
                assignmentNodeRegistryRepository.findByTemplateId(templateId) + request.getField().getFieldId();

        // 수정 중에 변경된 데이터가 있는지 확인
        validateNotModifiedSinceFetched(complianceId, assignmentNodeRegistryId, request);

        // complianceRequest 조회
        ComplianceRequest complianceRequest = complianceRequestRepository.findById(complianceId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        // assignmentNodeRegistry 조회
        AssignmentNodeRegistry assignmentNodeRegistry =
                assignmentNodeRegistryRepository.findById(assignmentNodeRegistryId)
                        .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        // 업무 담당자 등록 및 변경
        insertOrUpdateManager(complianceRequest, assignmentNodeRegistry, request);

        // 프로젝트 마감일, 상태 변경
        updateEndDateAndStatus(complianceId, assignmentNodeRegistryId, request);

        // 프로젝트 진행률이 100%이면 상태값을 completed로 변경
        setCompleted(complianceId, complianceRequest);

        // 응답 변경
        updateResponse(complianceId, assignmentNodeRegistryId, request);

        return ComplianceDetailContentResponseDto.from(complianceRequest, areaId);
    }


    // 수정 중에 변경된 데이터가 있는지 확인
    private void validateNotModifiedSinceFetched(Long complianceId,
            Integer assignmentNodeRegistryId, ComplianceDetailContentRequestDto request) {
        LocalDateTime lastModifiedAt = findLatestModifiedAt(complianceId, assignmentNodeRegistryId);
        LocalDateTime fetchedAt = request.getFetchedAt();

        boolean isModifiedAfterFetch = lastModifiedAt.isAfter(fetchedAt);
        boolean isModifiedEqualFetch = lastModifiedAt.isEqual(fetchedAt);

        if (isModifiedAfterFetch || isModifiedEqualFetch) {
            throw new CustomException(ErrorCode.RESOURCE_MODIFIED_CONFLICT);
        }
    }

    private LocalDateTime findLatestModifiedAt(Long complianceId, Integer assignmentNodeRegistryId) {
        LocalDateTime aw = assignWorkRepository.findLastModifiedAt(complianceId, assignmentNodeRegistryId);
        LocalDateTime ma = managerAssignmentRepository.findLastModifiedAt(complianceId, assignmentNodeRegistryId);
        LocalDateTime cr = complianceResponseRepository.findLastModifiedAt(complianceId, assignmentNodeRegistryId);

        return Stream.of(aw, ma, cr)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);
    }

    @Transactional
    public void insertOrUpdateManager(ComplianceRequest complianceRequest,
            AssignmentNodeRegistry assignmentNodeRegistry, ComplianceDetailContentRequestDto request) {

        List<TaskManagerDto> taskManagers = request.getField()
                .getTaskManager();

        int managerNumber = 0;

        for (int i = 0; i < taskManagers.size(); i++) {
            managerNumber = managerNumber + 1;

            if (taskManagers.get(i) == null) {
                continue;
            }

            Long taskManagerId = taskManagers.get(i)
                    .getId();
            User user = userRepository.findById(taskManagerId)
                    .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

            // 업무 담당자 조회
            ManagerAssignment foundManager = managerAssignmentRepository.findByComplianceIdAndNodeAndManagerNumber(
                    complianceRequest.getId(), assignmentNodeRegistry.getId(), (byte) managerNumber);

            if (foundManager == null) { // 담당자가 배정이 안 되어 있다면
                // 업무 담당자를 저장
                ManagerAssignment manager = ManagerAssignment.create(
                        (byte) (managerNumber), complianceRequest, assignmentNodeRegistry, user);
                managerAssignmentRepository.save(manager);
            } else if (!(foundManager.getManager()
                    .getId()
                    .equals(taskManagerId))) { // 기존 담당자와 request의 담당자가 다르면
                // 업무 담당자를 삭제
                foundManager.changeIsDeleted(true);
                managerAssignmentRepository.flush();

                // 업무 담당자를 저장
                ManagerAssignment manager = ManagerAssignment.create(
                        (byte) (managerNumber), complianceRequest, assignmentNodeRegistry, user);
                managerAssignmentRepository.save(manager);
                managerAssignmentRepository.flush();
            }
        }
    }

    @Transactional
    public void updateEndDateAndStatus(Long complianceId, Integer assignmentNodeRegistryId,
            ComplianceDetailContentRequestDto request) {
        String projectEndDate = request.getField()
                .getProjectEndDate();
        Boolean isDone = request.getField()
                .getProgressStatus();
        LocalDateTime formattedProjectEndDate = ParseDateTime.dateFomat(projectEndDate, true);

        // AssignWork 조회
        AssignWork aw = assignWorkRepository.findByComplianceIdAndNode(complianceId, assignmentNodeRegistryId);

        // 프로젝트 마감일, 상태 변경
        aw.changeDeadline(formattedProjectEndDate);
        aw.changeIsDone(isDone);
    }

    @Transactional
    public void setCompleted(Long complianceId, ComplianceRequest complianceRequest) {
        TaskCountDto taskCount = assignWorkRepository.countTaskStatusByComplianceRequestId(complianceId);
        if (taskCount.getProgress() == 100) {
            complianceRequest.changeStatus(ComplianceRequestStatus.COMPLETED);
            complianceRequestRepository.flush();
        }
    }

    @Transactional
    public void updateResponse(Long complianceId, Integer assignmentNodeRegistryId,
            ComplianceDetailContentRequestDto request) {
        List<ControlItemsDto> controlItems = request.getField()
                .getControlItems();

        // 응답 추출
        List<ComplianceResponseAnswer> answers = controlItems.stream()
                .flatMap(value -> value.getDetails()
                        .stream()
                        .map(DetailsDto::getAnswer))
                .toList();

        // responseNodeRegistry 조회
        List<ResponseNodeRegistry> responseNodeRegistry =
                responseNodeRegistryRepository.findByAssignmentNodeRegistryId(assignmentNodeRegistryId);

        // 응답 변경
        for (int i = 0; i < responseNodeRegistry.size(); i++) {
            ComplianceResponse res = complianceResponseRepository.findByComplianceIdAndNode(
                    complianceId, responseNodeRegistry.get(i)
                            .getId());
            res.changeAnswer(answers.get(i));
            complianceResponseRepository.flush();
        }
    }
}
