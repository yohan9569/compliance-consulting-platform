package com.kybodts.kybodts.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // → 400 BAD_REQUEST
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "001", "잘못된 입력입니다."),
    EMAIL_MISMATCH(HttpStatus.BAD_REQUEST, "002", "이메일이 다릅니다. 인증을 다시 진행해주세요."),
    INVALID_AUTH_CODE(HttpStatus.BAD_REQUEST, "003", "인증번호가 일치하지 않습니다."),
    EXPIRED_AUTH_CODE(HttpStatus.BAD_REQUEST, "004", "인증 유효시간이 초과되었습니다."),
    DUPLICATE_EMAIL(HttpStatus.BAD_REQUEST, "005", "이미 등록된 이메일입니다. 다른 이메일을 사용해 주세요."),
    SAME_AS_OLD_PASSWORD(HttpStatus.BAD_REQUEST, "006", "이전 비밀번호와 동일한 비밀번호는 사용할 수 없습니다."),
    DUPLICATE_COMPANY_NAME(HttpStatus.BAD_REQUEST, "007", "이미 등록된 회사명입니다."),
    DUPLICATE_BUSINESS_NO(HttpStatus.BAD_REQUEST, "008",
            "입력한 사업자등록번호로 고객사가 이미 등록되어 있습니다.\n소속에 고객사명을 입력하여 기존 등록된 정보를 불러와 주세요."),
    DUPLICATE_CLIENT_CODE(HttpStatus.BAD_REQUEST, "009",
            "입력한 고객사 코드로 고객사가 이미 등록되어 있습니다.\n소속에 고객사명을 입력하여 기존 등록된 정보를 불러와 주세요."),
    MAX_UPLOAD_SIZE_EXCEEDED(HttpStatus.BAD_REQUEST, "010", "최대 2GB까지 업로드 가능합니다."),
    DUPLICATE_TASK_MANAGER(HttpStatus.BAD_REQUEST, "029", "같은 분야에 동일한 업무담당자가 중복 할당되었습니다."),
    UNSUPPORTED_FILE_EXTENSION(HttpStatus.BAD_REQUEST, "031", "허용되지 않은 파일 형식 입니다."),


    // → 401 UNAUTHORIZED
    LOGIN_REQUIRED(HttpStatus.UNAUTHORIZED, "025", "로그인이 필요합니다."),
    TEMP_PASSWORD_LOGIN(HttpStatus.UNAUTHORIZED, "012", "임시 비밀번호로 로그인하셨습니다. 비밀번호를 변경해 주세요."),
    INVALID_USERNAME_OR_PASSWORD(HttpStatus.UNAUTHORIZED, "013", "이메일, 비밀번호를 확인해주세요."),

    // → 403 FORBIDDEN
    UNAUTHORIZED(HttpStatus.FORBIDDEN, "011", "권한이 없습니다."),
    ACCOUNT_DISABLED(HttpStatus.FORBIDDEN, "014", "사용할 수 없는 계정입니다. 관리자에게 문의해 주세요."),
    ACCOUNT_LOCKED(HttpStatus.FORBIDDEN, "015", "비밀번호가 5번 잘못 입력되어 계정이 비활성화 되었습니다. 관리자에게 문의해 주세요."),


    // → 404 NOT_FOUND
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "016", "존재하지 않는 계정입니다. 이메일이 맞는지 확인해 주세요."),
    ENTITY_NOT_FOUND(HttpStatus.NOT_FOUND, "017", "데이터가 없습니다."),
    FILE_NOT_FOUND(HttpStatus.NOT_FOUND, "018", "파일이 없습니다."),


    // → 409 CONFLICT
    EMAIL_ALREADY_VERIFIED(HttpStatus.CONFLICT, "019", "이미 신청하신 인증입니다."),
    RESOURCE_MODIFIED_CONFLICT(HttpStatus.CONFLICT, "030", "해당 분야의 정보가 변경되었습니다. 변경된 내용 확인 후 다시 저장해 주세요."),

    // → 423 LOCKED
    PROJECT_UNDER_REVIEW(HttpStatus.LOCKED, "020", "관리자가 검토중인 프로젝트입니다. 담당자 배정 시 신청자에게 안내 메일이 발송됩니다."),

    // → 429 TOO_MANY_REQUESTS
    TOO_MANY_RESEND_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "021", "재발송 횟수가 너무 많습니다. 1시간 후 다시 시도해 주세요."),

    // → 500 INTERNAL_SERVER_ERROR
    FILE_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "022", "파일 저장 중 오류가 발생했습니다."),
    INVALID_FILE_PATH(HttpStatus.INTERNAL_SERVER_ERROR, "023", "파일 경로가 잘못되었습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "024", "서버 오류가 발생했습니다."),
    FIRST_LOGIN_REQUIRED(HttpStatus.INTERNAL_SERVER_ERROR, "026", "최초 로그인입니다.\n 비밀번호를 재설정해주세요."),
    RESET_PASSWORD_REQUIRED(HttpStatus.INTERNAL_SERVER_ERROR, "027", "임시 비밀번호로 로그인하였습니다.\n비밀번호를 재설정해주세요."),
    MISSING_COMPLIANCE_DATA(HttpStatus.INTERNAL_SERVER_ERROR, "028", "해당 요청에 필요한 컴플라이언스 데이터가 누락되었습니다."),
    SESSION_ALREADY_EXISTS(HttpStatus.CONFLICT, "100", "접속 중입니다."),
    SESSION_EXPIRED(HttpStatus.UNAUTHORIZED, "101", "세션이 만료되었습니다.\n 다시 로그인해 주세요.");
    private final HttpStatus status;
    private final String customCode;
    private final String message;
}
