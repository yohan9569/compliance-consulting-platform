# 컴플라이언스 관리 시스템 - 백엔드 작업물

> 포트폴리오용 프로젝트 정리본  
> 본 저장소는 실제 운영 중인 프로젝트의 복사본이며, 포트폴리오 공개를 위해 작업한 부분만 선별하여 정리했습니다.

## 📋 프로젝트 개요

컴플라이언스(규정 준수) 컨설팅 시스템의 백엔드 API 개발 프로젝트입니다. ISO 27001, ISMS-P 등 다양한 컴플라이언스 템플릿을 관리하고, 컴플라이언스 인증을 받기 위해 컨설팅을 신청한 클라이언트와 컨설팅 담당자 간의 협업을 지원하는 시스템입니다.

### 주요 기능
- 컴플라이언스 요청 생성 및 관리
- 템플릿 기반 컴플라이언스 항목 관리
- 담당자 할당 및 업무 진행 상황 추적
- 응답 데이터 관리 및 첨부파일 처리
- 관리자/클라이언트 권한별 기능 분리

## 🛠 기술 스택

### Backend
- **Java 17**
- **Spring Boot 3.3.10**
- **Spring Data JPA** - ORM
- **MyBatis** - 복잡한 조회 쿼리 처리
- **Hibernate Envers** - 엔티티 변경 이력 관리
- **Spring Security** - 인증/인가
- **Redis** - 캐싱
- **MySQL 8.0** - 데이터베이스

### Infrastructure
- **GitLab CI/CD** - 자동 빌드 및 배포
- **Nexus Repository** - 사설 Maven 저장소
- **Docker** - 컨테이너 기반 배포

### 개발 도구
- **Gradle** - 빌드 도구
- **Swagger (OpenAPI)** - API 문서화

## 📁 프로젝트 구조

### 저의 작업 범위

본 프로젝트에서 작업한 주요 영역은 다음과 같습니다:

```
src/main/java/com/kybodts/kybodts/
├── controller/compliance/        # 컴플라이언스 API 컨트롤러 (작업)
├── service/compliance/           # 컴플라이언스 비즈니스 로직 (작업)
│   └── templateBuilder/          # 템플릿 빌더 전략 패턴 구현 (작업)
├── entity/compliance/            # 컴플라이언스 관련 엔티티 (작업)
├── repository/                   # 데이터 접근 계층
│   ├── compliance/               # 컴플라이언스 관련 Repository (작업)
│   └── [기타 컴플라이언스 관련 Repository] (작업)
├── dto/compliance/               # 컴플라이언스 데이터 전송 객체 (작업)
├── mapper/                       # MyBatis 매퍼 인터페이스
│   └── [컴플라이언스 관련 Mapper] (작업)
├── config/cache/                 # Redis 캐시 설정 (작업)
├── common/utils/
│   ├── BaseTimeEntity.java       # JPA Auditing (작업)
│   └── CustomRevisionEntity.java # Hibernate Envers (작업)
└── service/mail/
    └── ComplianceMailService.java # 컴플라이언스 메일 서비스 (작업)
```

### 참고: 다른 팀 작업 영역

- **A팀 (Security, Mail 등 인프라)**: Security 설정, 일반 Mail 서비스 등
- **공통**: Exception 처리, Standard DTO

## 👨‍💻 작업 결과물

본 프로젝트에서 **백엔드 B팀 팀장**으로 컴플라이언스 API 비즈니스 로직을 전담 개발했습니다.

### 1. 엔티티 설계

#### Polymorphic Association 도입
복잡한 도메인 구조에서 **다형성 연관관계(Polymorphic Association)** 개념을 도입하여 문제를 해결했습니다.

**문제 상황:**
- 요구사항에는 ISO 27001과 ISMS-P 두 가지 템플릿 타입이 존재, 하지만 실제 운영 시 더 많은 템플릿이 추가 됨을 확인
- 각 템플릿은 서로 다른 구조를 가지지만, 담당자 할당(`AssignmentNodeRegistry`)과 응답(`ResponseNodeRegistry`)은 공통적으로 필요
- 템플릿을 통합할 경우 새로운 템플릿 추가가 어렵고, 템플릿 타입별로 별도 테이블을 만들면 중복이 발생하고 확장성이 떨어짐

**해결 방법:**
- `AssignmentNodeRegistry`와 `ResponseNodeRegistry`를 중간 테이블로 설계
- 각 템플릿의 깊이별 엔티티(Iso27001SecondLevel, IsmsPSecondLevel 등)와 OneToOne 관계로 연결
- 하나의 Registry가 여러 템플릿 타입을 지원할 수 있도록 설계 (Polymorphic Association, 다형성 연관관계)

```java
// AssignmentNodeRegistry - 다형성 연관관계 예시
@Entity
public class AssignmentNodeRegistry {
    @Id
    private Integer id;
    
    // ISO 27001 템플릿과의 관계
    @OneToOne(mappedBy = "assignmentNodeRegistry")
    private Iso27001SecondLevel iso27001SecondLevel;
    
    // ISMS-P 템플릿과의 관계
    @OneToOne(mappedBy = "assignmentNodeRegistry")
    private IsmsPSecondLevel ismsPSecondLevel;
    
    // 공통 관계
    @OneToMany(mappedBy = "assignmentNodeRegistry")
    private List<AssignWork> assignWorks;
}
```

#### 연관관계 최적화
- **Lazy Loading** 전략 적용: N+1 문제 방지를 위해 `@OneToMany`는 기본적으로 `LAZY` 로딩
- **Fetch Join** 활용: 필요한 경우에만 명시적으로 JOIN하여 조회
- **JPA Entity Graph**: `@NamedEntityGraph`를 활용한 쿼리 최적화
- **JPA Auditing**: `@EnableJpaAuditing`과 `BaseTimeEntity`를 통한 생성/수정 시간 자동 관리
- **Hibernate Envers**: `@Audited` 어노테이션을 통한 엔티티 변경 이력 관리

### 2. 주요 아키텍처 및 설계 패턴

#### Strategy Pattern + Template Method Pattern
템플릿 타입(ISO 27001, ISMS-P)에 따라 다른 로직을 처리하기 위해 **전략 패턴**과 **템플릿 메서드 패턴**을 적용했습니다.

**구조:**
```
TemplateStrategyProvider (전략 제공자)
    ├── TemplateBuilderInterface (템플릿 빌더 전략)
    │   ├── Iso27001TemplateBuilder
    │   └── IsmsPTemplateBuilder
    └── ComplianceDetailFillerInterface (상세 데이터 채우기 전략)
        └── ComplianceDetailFillerAbstract (템플릿 메서드)
            ├── Iso27001ComplianceDetailFiller
            └── IsmsPComplianceDetailFiller
```

**장점:**
- 새로운 템플릿 타입 추가 시 기존 코드 수정 없이 확장 가능
- 각 템플릿별 로직이 명확히 분리되어 유지보수성 향상
- 공통 로직은 추상 클래스에서 관리하고, 템플릿별 특화 로직만 구현

#### 서비스 계층 구조
- **Controller**: HTTP 요청/응답 처리
- **Service**: 비즈니스 로직 처리
  - `ComplianceAdminService`: 관리자 기능
  - `ComplianceClientService`: 클라이언트 기능
  - `ComplianceDetailContentService`: 상세 내용 조회
- **Repository**: 데이터 접근 계층
  - JPA Repository: 기본 CRUD
  - MyBatis Mapper: 복잡한 조회 쿼리

### 3. 성능 최적화

#### Redis Cache 적용
컴플라이언스 템플릿 데이터는 변경이 거의 없고, 반복적으로 조회되는 특성상 **Redis 캐싱**을 적용했습니다.

**캐시 전략:**
- 템플릿 트리 전체 조회: `templateTree:{templateType}:all`
- 템플릿 상세 조회: `templateTree:{templateType}:detail`
- 1뎁스 목록 조회: `templateTree:{templateType}:firstLevelList`

**구현 특징:**
- 타입별 직렬화 설정: DTO 타입에 맞는 `Jackson2JsonRedisSerializer` 설정
- 캐시 오류 처리: `CustomCacheErrorHandler`를 통해 캐시 오류 시에도 애플리케이션 정상 동작 보장
- TTL 설정: 템플릿 데이터 특성상 사실상 영구 캐싱 (필요시 TTL 설정 가능)

```java
@Cacheable(value = "templateTree:iso27001:detail", key = "#templateId + ':' + #firstLevelId")
public ComplianceDetailResponseDto buildDetail(Integer templateId, Integer firstLevelId) {
    // 캐시 미스 시에만 실행
}
```

#### Native Query를 통한 쿼리 최적화
복잡한 다형성 연관관계와 도메인 구조로 인해 JPA 자동 생성 쿼리가 비효율적이었습니다.

**문제:**
- Fetch Join과 Lazy Loading으로도 해결되지 않는 중복 조회 발생
- 불필요한 JOIN으로 인한 성능 저하
- 템플릿 타입별로 다른 테이블을 조회해야 하는 상황

**해결:**
- Native Query를 사용하여 필요한 테이블만 명시적으로 JOIN
- 템플릿 타입별로 최적화된 쿼리 작성 (ISO 27001용, ISMS-P용)
- `DISTINCT` 키워드로 중복 결과 제거

```java
@Query(value = """
    SELECT DISTINCT cr.*
    FROM compliance_response cr
    LEFT JOIN compliance_attachment f ON cr.id = f.response_id
    JOIN response_node_registry rnr ON cr.response_node_registry_id = rnr.id
    JOIN iso27001_4depth fl ON fl.response_node_registry_id = rnr.id
    WHERE cr.compliance_request_id = :complianceId
    """, nativeQuery = true)
List<ComplianceResponse> findByComplianceIdForIso27001(@Param("complianceId") Long complianceId);
```

### 4. CI/CD 파이프라인

사설망 온프레미스 환경에서 GitLab CI/CD를 구성했습니다.

**파이프라인 구조:**
1. **Build Stage**: Gradle을 사용한 JAR 빌드
2. **Deploy Stage**: SSH를 통한 원격 서버 배포
   - 기존 JAR 백업
   - 새 JAR 전송
   - 프로세스 재시작

**특징:**
- Nexus Repository를 통한 의존성 관리
- Docker 기반 GitLab Runner
- 배포 전 기존 프로세스 안전 종료
- 배포 후 프로세스 실행 확인

## 🔒 보안 및 민감 정보 처리

본 저장소는 포트폴리오용으로 정리되었으며, 다음 정보는 제거되거나 가려졌습니다:
- 데이터베이스 연결 정보
- 서버 IP 및 호스트 정보
- API 키 및 비밀번호
- 실제 도메인 및 이메일 주소

## 📝 관련 문서

- **[작업 과정 및 문제 해결](./WORK_PROCESS.md)**: 상세한 작업 과정, 문제 해결 과정, 협업 경험
- **[엔티티 설계 문서](./ENTITY_DESIGN.md)**: Polymorphic Association 설계, 엔티티 구조, 연관관계 최적화

## 🚀 실행 방법

> ⚠️ **주의**: 본 저장소는 포트폴리오용으로 정리된 것으로, 실제 실행을 위한 설정이 완전하지 않을 수 있습니다.

1. 환경 변수 설정
   - 데이터베이스 연결 정보
   - Redis 연결 정보
   - 메일 서버 설정

2. 의존성 설치
```bash
./gradlew build
```

3. 애플리케이션 실행
```bash
./gradlew bootRun
```

## 📚 참고 자료

- [Spring Boot 공식 문서](https://spring.io/projects/spring-boot)
- [JPA 공식 문서](https://spring.io/projects/spring-data-jpa)
- [Hibernate Envers 문서](https://hibernate.org/orm/envers/)
- [Redis 공식 문서](https://redis.io/documentation)

## 📄 라이선스

본 프로젝트는 포트폴리오용으로 정리되었으며, 실제 운영 코드와는 다를 수 있습니다.

