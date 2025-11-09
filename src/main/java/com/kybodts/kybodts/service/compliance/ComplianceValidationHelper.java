package com.kybodts.kybodts.service.compliance;

import com.kybodts.kybodts.entity.User;
import com.kybodts.kybodts.exception.CustomException;
import com.kybodts.kybodts.exception.ErrorCode;
import com.kybodts.kybodts.repository.ComplianceRequestRepository;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class ComplianceValidationHelper {

    ComplianceRequestRepository requestRepository;

    // 엔드포인트 파라미터 조합 검증 - 요청과 템플릿 id 가 서로 맞는지
    public void validateTemplateRequestMatch(Integer templateId, Long complianceId) {
        if (!requestRepository.existsByTemplateIdAndId(templateId, complianceId)) {
            throw new CustomException(ErrorCode.INVALID_INPUT_VALUE);
        }
    }

    //getuser
    public Optional<User> getUser() {
        try {
            Authentication auth = SecurityContextHolder.getContext()
                    .getAuthentication();

            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                Object principal = auth.getPrincipal();

                if (principal instanceof User user) {
                    return Optional.of(user);
                } else {
                    log.warn("Unexpected principal type: {}", principal.getClass()
                            .getName());
                }
            }
        } catch (Exception e) {
            log.error("Failed to get user from security context: {}", e.getMessage(), e);
        }

        return Optional.empty();
    }

    //Optional이 필요한 경우와 예외 던지는 경우 둘 다 지원
    public User getRequiredUser() {
        return getUser().orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED));
    }

    // 요청한 사용자가 신청자인지 확인
    public void checkUserBelongsToSameDepartmentAndCompany(Long complianceId) {
        User user = getRequiredUser();
        boolean isSameOrg = requestRepository.hasSameDepartmentAndCompany(complianceId, user.getId()) == 1;
        if (!isSameOrg) {
            throw new CustomException(ErrorCode.UNAUTHORIZED);
        }
    }

    // 권한이 있는 관리자인지 확인
    public void checkAdminRole(Long complianceId) {
        User user = getUser().orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED));
        Long userId = user.getId();
        boolean hasAccessToRequest =
                requestRepository.hasPermissionAsAdminForCompliance(complianceId, userId) == 1;
        if (!hasAccessToRequest) {
            throw new CustomException(ErrorCode.UNAUTHORIZED);
        }
    }
}
