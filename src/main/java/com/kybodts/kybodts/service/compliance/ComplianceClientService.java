package com.kybodts.kybodts.service.compliance;

import com.kybodts.kybodts.dto.compliance.AssignWorkDto;
import com.kybodts.kybodts.dto.compliance.ComplianceApplyRequestDto;
import com.kybodts.kybodts.dto.compliance.ComplianceDetailHeaderGetResponseDto;
import com.kybodts.kybodts.dto.compliance.ComplianceResponseDto;
import com.kybodts.kybodts.dto.compliance.FirstLevelDto;
import com.kybodts.kybodts.dto.compliance.InProgressDto;
import com.kybodts.kybodts.dto.compliance.InProgressResponseDto;
import com.kybodts.kybodts.dto.compliance.TaskCountDto;
import com.kybodts.kybodts.dto.mail.ComplianceMailDto;
import com.kybodts.kybodts.entity.Company;
import com.kybodts.kybodts.entity.User;
import com.kybodts.kybodts.entity.compliance.AssignmentNodeRegistry;
import com.kybodts.kybodts.entity.compliance.ComplianceRequest;
import com.kybodts.kybodts.entity.compliance.ComplianceRequestStatus;
import com.kybodts.kybodts.entity.compliance.ComplianceResponseAnswer;
import com.kybodts.kybodts.entity.compliance.ResponseNodeRegistry;
import com.kybodts.kybodts.entity.compliance.Template;
import com.kybodts.kybodts.exception.CustomException;
import com.kybodts.kybodts.exception.ErrorCode;
import com.kybodts.kybodts.mapper.AssignWorkMapper;
import com.kybodts.kybodts.mapper.AssignmentNodeRegistryMapper;
import com.kybodts.kybodts.mapper.ComplianceMapper;
import com.kybodts.kybodts.mapper.ComplianceResponseMapper;
import com.kybodts.kybodts.mapper.ResponseNodeRegistryMapper;
import com.kybodts.kybodts.repository.AssignWorkRepository;
import com.kybodts.kybodts.repository.ComplianceRequestRepository;
import com.kybodts.kybodts.repository.ComplianceTemplateRepository;
import com.kybodts.kybodts.repository.UserRepository;
import com.kybodts.kybodts.service.compliance.templateBuilder.TemplateBuilderInterface;
import com.kybodts.kybodts.service.compliance.templateBuilder.TemplateStrategyProvider;
import com.kybodts.kybodts.service.mail.ComplianceMailService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class ComplianceClientService {

    AssignWorkRepository assignWorkRepository;
    ComplianceMapper complianceMapper;
    ComplianceRequestRepository complianceRequestRepository;
    UserRepository userRepository;
    ComplianceTemplateRepository complianceTemplateRepository;
    AssignmentNodeRegistryMapper assignmentNodeRegistryMapper;
    AssignWorkMapper assignWorkMapper;
    ResponseNodeRegistryMapper responseNodeRegistryMapper;
    ComplianceResponseMapper complianceResponseMapper;
    ComplianceMailService complianceMailService;
    ComplianceValidationHelper validationHelper;
    TemplateStrategyProvider templateStrategyProvider;

    @Transactional
    public void applyCompliance(ComplianceApplyRequestDto dto) {
//        User requester = findRequester(dto.getRequesterId());
        User requester = findRequester(getUserInfo().getId());
        Template template = findTemplate(dto.getTemplateId());

        log.info(String.valueOf(requester.getId()));
        checkDuplicateRequest(template, requester);

        ComplianceMailDto mailDto = complianceMailService.applyMailForm(template.getId(), requester.getClient()
                .getCompany()
                .getId());
        complianceMailService.sendMail(mailDto.getAddress(), mailDto.getTitle(), mailDto.getMessage());

        ComplianceRequest complianceRequest = createComplianceRequest(dto, requester, template);
        createAssignWorks(complianceRequest, template);
        createComplianceResponses(complianceRequest, template);
    }

    // 1. 요청자 조회
    private User findRequester(Long requesterId) {
        return userRepository.findById(requesterId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
    }

    // 2. 템플릿 조회
    private Template findTemplate(Integer templateId) {
        return complianceTemplateRepository.findById(templateId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
    }

    // 3. ComplianceRequest 저장
    private ComplianceRequest createComplianceRequest(ComplianceApplyRequestDto dto, User requester,
            Template template) {
        return complianceRequestRepository.save(dto.toEntity(requester, template));
    }

    // 4. AssignWork 저장
    private void createAssignWorks(ComplianceRequest complianceRequest, Template template) {
        List<AssignmentNodeRegistry> registries =
                assignmentNodeRegistryMapper.findByTemplateId(template.getId());

        for (AssignmentNodeRegistry registry : registries) {
            AssignWorkDto workDto = new AssignWorkDto(
                    complianceRequest.getId(), registry.getId(), null, LocalDateTime.now(), LocalDateTime.now()
            );
            assignWorkMapper.insertAssignWork(workDto);
        }
    }

    // 5. ComplianceResponse 저장
    private void createComplianceResponses(ComplianceRequest complianceRequest, Template template) {
        List<ResponseNodeRegistry> responseRegistries =
                responseNodeRegistryMapper.findByTemplateId(template.getId());

        for (ResponseNodeRegistry responseNodeRegistry : responseRegistries) {
            ComplianceResponseDto responseDto = new ComplianceResponseDto(
                    complianceRequest.getId(),
                    responseNodeRegistry.getId(),
                    null,
                    ComplianceResponseAnswer.UNSELECTED,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );
            complianceResponseMapper.insertComplianceResponse(responseDto);
        }
    }

    // 재 신청 검증 로직
    private void checkDuplicateRequest(Template template, User requester) {
        Company company = requester.getClient()
                .getCompany();
        boolean existsByDepartment = complianceRequestRepository.existsByTemplateAndRequester_Department(template,
                requester.getDepartment());
        boolean existsByCompany = complianceRequestRepository.existsByTemplateAndRequester_Client_Company(template,
                company);

        if (existsByDepartment && existsByCompany) {
            throw new CustomException(ErrorCode.EMAIL_ALREADY_VERIFIED);
        }
    }

    // 사용자 상세 헤더 조회
    @Transactional
    public ComplianceDetailHeaderGetResponseDto getComplianceDetailHeader(Integer templateId, Long complianceId) {

        // templateId와 complianceId가 일치한지 확인
        validationHelper.validateTemplateRequestMatch(templateId, complianceId);

        // 요청자가 신청자인지 확인
        validationHelper.checkUserBelongsToSameDepartmentAndCompany(complianceId);

        // 아이디를 활용하여 요청한 컴플라이언스 객체를 찾아 반환
        ComplianceRequest complianceRequest = complianceRequestRepository.findById(complianceId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        // 상태가 신청중일때는 에러 반환
        if (complianceRequest.getStatus() == ComplianceRequestStatus.APPLIED) {
            throw new CustomException(ErrorCode.PROJECT_UNDER_REVIEW);
        }

        // 업무 완료, 미완료 횟수
        TaskCountDto taskCount = assignWorkRepository.countTaskStatusByComplianceRequestId(
                complianceRequest.getId());

        // 1_Depth 리스트
        TemplateBuilderInterface treeBuilder = templateStrategyProvider.getTreeBuilder(templateId);
        List<FirstLevelDto> firstLevelList = treeBuilder.getFirstLevelList(templateId);

        return ComplianceDetailHeaderGetResponseDto.from(
                complianceRequest,
                taskCount,
                firstLevelList
        );
    }

    // 진행 중인 컴플라이언스 내역 조회
    @Transactional(readOnly = true)
    public List<InProgressResponseDto> getComplianceInProgress() {
        // 로그인한 사용자
        User user = validationHelper.getUser()
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        Long companyId = user.getClient()
                .getCompany()
                .getId();

        String department = user.getDepartment();

        // MyBatis
        List<InProgressDto> content = complianceMapper.getInProgressCompliances(companyId, department);

        // LinkedHashMap 으로 변환
        LinkedHashMap<Long, InProgressDto> contentMap = content.stream()
                .collect(Collectors.toMap(
                        InProgressDto::getComplianceId,
                        item -> item,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));

        // id 추출
        List<Long> complianceIds = content.stream()
                .map(InProgressDto::getComplianceId)
                .toList();

        // 완료, 미완료된 업무 수를 계산
        List<TaskCountDto> taskCounts = assignWorkRepository.countTaskStatusByComplianceRequestId(complianceIds);

        // Map 으로 변환
        Map<Long, TaskCountDto> taskCountsMap = taskCounts.stream()
                .collect(Collectors.toMap(TaskCountDto::getComplianceId, item -> item));

        // responseDto 생성
        List<InProgressResponseDto> responseDto = new ArrayList<>();
        for (Long id : contentMap.keySet()) {
            responseDto.add(InProgressResponseDto.from(contentMap.get(id), taskCountsMap.get(id)));
        }

        return responseDto;
    }

    private User getUserInfo() {
        Authentication auth = SecurityContextHolder.getContext()
                .getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            Object principal = auth.getPrincipal();

            // principal이 User 엔티티일 때 처리
            if (principal instanceof User user) {
                return user; // 로그인한 사용자 정보 반환
            } else {
                log.warn("Unexpected principal type: {}", principal.getClass()
                        .getName());
            }
        }
        return null;
    }
}
